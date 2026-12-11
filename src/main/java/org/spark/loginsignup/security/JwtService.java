package org.spark.loginsignup.security;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import javax.security.auth.Subject;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey ;

    @Value(("${jwt.expiration}"))
    private long jwtExpiration ;


    // creation of token
    public String generateToken (String email , String role) {
        // roles in the token , we extract it from the token
        Map<String,Object> extraClaims = new HashMap<>() ;
        extraClaims.put("role",role) ;

        return Jwts.builder()
                .claims(extraClaims)
                .subject(email)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(getSignInKey())
                .compact() ;
    }

    // read the name from the username
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject) ;
    }


    // check if token is valid or not

    public boolean isValid (String token , UserDetails userDetails) {
        final String username = extractUsername(token) ;
        return (username.equals(userDetails.getUsername())&&!isTokenExpired(token)) ;
    }


    private boolean isTokenExpired (String token) {
        return extractExpiration(token).before(new Date()) ;
    }

    private Date extractExpiration (String token) {
        return extractClaim(token , Claims::getExpiration) ;
    }



    //opens the token and pulls out any single piece of info

    public  <T> T extractClaim (String token , Function<Claims,T> claimsResolver) {
        final Claims claims = extraactAllClaims(token)  ;
        return claimsResolver.apply(claims) ;
    }

    private Claims extraactAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSignInKey())
                .build()
                .parseSignedClaims(token)
                .getPayload() ;
    }


    // generate porper signature key with the help of secrect key
    private SecretKey getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey) ;
        return Keys.hmacShaKeyFor(keyBytes) ;
    }
}
