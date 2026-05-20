package org.example.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;
import java.util.Map;

public class JwtUtils {
    //生成JWT令牌,给出密钥,有效时间12小时
    //包括生成令牌generateToken和解析令牌parseToken方法
    private static final String SECRET_KEY = "secret";
    private static final long EXPIRATION_TIME = 12 * 60 * 60 * 1000;

    public static String generatToken(Map<String, Object> claims){
        return Jwts.builder()
                .signWith(SignatureAlgorithm.HS256,SECRET_KEY) //加密算法和密钥
                .addClaims(claims) //添加自定义信息
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))//有效时间
                .compact();//生成令牌
    }

    public static Claims parseToken(String token) throws Exception{
        return Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token)
                .getBody();
    }
}
