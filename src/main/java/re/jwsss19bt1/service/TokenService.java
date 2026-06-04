package re.jwsss19bt1.service;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;
import java.util.concurrent.TimeUnit;

public class TokenService {

    private final String SECRET_KEY = "superSecretKey";

    //  FIX: 15 phút đúng nghiệp vụ
    private final long ACCESS_TOKEN_EXPIRATION_MS =
            TimeUnit.MINUTES.toMillis(15);

    // tạo access token
    public String generateAccessToken(String username) {

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + ACCESS_TOKEN_EXPIRATION_MS);

        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
                .compact();
    }

    // validate token
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .setSigningKey(SECRET_KEY)
                    .parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // helper để debug thời gian hết hạn
    public Date getExpiration(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token)
                .getBody()
                .getExpiration();
    }
    public class Main {

        public static void main(String[] args) throws Exception {

            TokenService tokenService = new TokenService();

            String token = tokenService.generateAccessToken("huy123");

            System.out.println("TOKEN: " + token);

            System.out.println("VALID ngay lúc tạo: "
                    + tokenService.validateToken(token));

            System.out.println("EXPIRATION TIME: "
                    + tokenService.getExpiration(token));

            // giả lập check ngay lập tức
            Thread.sleep(2000);

            System.out.println("VALID sau 2s: "
                    + tokenService.validateToken(token));

            System.out.println("=> Token sẽ hết hạn sau ~15 phút (900 giây)");
        }
    }
}
