package com.korit.post_mini_project_back.jwt;

import com.korit.post_mini_project_back.entity.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtTokenProvider {

    private final SecretKey key;

    public JwtTokenProvider(@Value("${jwt.secret}") String secret) {
        key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String createAccessToken(User userEntity) {
        Date now = new Date();
        Long expiredTime = now.getTime() + (1000l * 60l * 60l * 24l);
        // 1초 * 1분 * 1시간 * 하루
        Date expiredDate = new Date(expiredTime);

        return Jwts.builder()
                .subject("server access token")
                .issuer("송다빈")
                .issuedAt(new Date())
                // 이 위의 3개는 있으나 없으나 상관이 없다
                .expiration(expiredDate)    // 필수
                .claim("userId", userEntity.getUserId())    // 필수
                .signWith(key, SignatureAlgorithm.HS256)    // 필수
                .compact();
    }

    // 토큰 검사 로직
    public boolean validateToken(String token) {
        Claims claims = null;
        try {
            JwtParser jwtParser = Jwts.parser()
                    .setSigningKey(key)
                    .build();
            jwtParser.parseClaimsJws(token);
            return true;
            // 클레임을 리턴해줌.
        } catch (JwtException e) {
            return false;
        }
    }

    public int getUserId(String token) {
        return (int) Jwts.parser()
                .setSigningKey(key)
                .build()
                // 여기 위까지가 parser
                .parseClaimsJws(token)
                .getPayload()
                .get("userId"); // Object 로 꺼내서 int 로 형변환을 시킴.
    }
}

// build 대신 compact 라는 메서드를 사용했을 뿐.
// expiration 은 명패의 사용 기간을 오래 주는 방법을 쓰거나 리프레쉬 라는 ss 토큰의 시간을 적게 둠
// ss 토큰은 명패이고 빼앗겨서 도용을 당하는 경우가 있기에 5분씩 짧은 단위로 쓰면 리프레시 코튼을 사용해서
// 서버에 갱신 받고 다시 즉, 임시 토큰을 발행.
// 사실 리프레시 토큰도 탈취 당하는 경우도 있다.

// 토큰을 만들 때 유저 정보가 필요해서 매개변수로 유저 엔티티를 가져옴
// id 는 몇번 user 인지 적어두는 것.