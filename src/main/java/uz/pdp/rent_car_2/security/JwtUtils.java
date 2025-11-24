package uz.pdp.rent_car_2.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtils {

    private final String secretKeyWord = "mySecretKeyForCarRentalSystemThatIsVeryLongAndSecure123456789012345678901234567890";

    public String generateToken(String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + 3600 * 1000 * 24); // 24 hours
        return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(generateKey())
                .compact();
    }

    private SecretKey generateKey() {
        return Keys.hmacShaKeyFor(secretKeyWord.getBytes());
    }

    public boolean isValidToken(String token) {
        try {
            Claims body = Jwts.parser()
                    .verifyWith(generateKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            Date expiration = body.getExpiration();
            return expiration.after(new Date());
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public String getSubject(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(generateKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject();
        } catch (Exception e) {
            throw new RuntimeException("User not Found");
        }
    }
}
