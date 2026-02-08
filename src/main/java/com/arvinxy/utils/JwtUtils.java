package com.arvinxy.utils;

import com.arvinxy.commons.BaseException;
import com.arvinxy.properties.SecurityProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Service;

import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Date;
import java.util.Map;

/**
 * @author arvin
 * @date 2026/02/01
 * <p>
 * JWT 相关服务
 */
@Service
@RequiredArgsConstructor
public class JwtUtils implements InitializingBean {

	private final SecurityProperties securityProperties;
	private final ObjectMapper objectMapper;

	private PrivateKey privateKey;
	private JwtParser jwtParser;

	/**
	 * 创建JWT令牌
	 *
	 * @param iss    JWT签发者标识
	 * @param sub    JWT主题信息
	 * @param claims JWT自定义声明集合
	 * @param exp    JWT过期时间（毫秒）
	 * @return 生成的JWT字符串
	 */
	public String createJwt(String iss, String sub, Map<String, ?> claims, long exp) {
		return Jwts.builder()
				.issuer(iss)
				.subject(sub)
				.issuedAt(new Date())
				.expiration(new Date(exp))
				.claims()
				.add(claims)
				.and()
				.signWith(privateKey)
				.compact();
	}

	/**
	 * 创建JWT令牌
	 *
	 * @param sub    JWT主题信息
	 * @param claims JWT自定义声明集合
	 * @param exp    JWT过期时间（毫秒）
	 * @return 生成的JWT字符串
	 */
	public String createJwt(String sub, Map<String, ?> claims, long exp) {
		return createJwt("ArvinXY", sub, claims, exp);
	}

	/**
	 * 创建JWT令牌
	 *
	 * @param sub    JWT主题信息
	 * @param claims JWT自定义声明集合
	 * @return 生成的JWT字符串
	 */
	public String createJwt(String sub, Map<String, ?> claims) {
		return createJwt(sub, claims, System.currentTimeMillis() + 3600_000L);
	}

	/**
	 * 创建JWT令牌
	 *
	 * @param sub JWT主题信息
	 * @return 生成的JWT字符串
	 */
	public String createJwt(String sub) {
		return createJwt(sub, null);
	}

	/**
	 * 创建JWT令牌
	 *
	 * @param sub JWT主题信息
	 * @param exp JWT过期时间（毫秒）
	 * @return 生成的JWT字符串
	 */
	public String createJwt(String sub, long exp) {
		return createJwt(sub, null, exp);
	}

	/**
	 * 解析JWT令牌并返回其载荷信息
	 *
	 * @param jwt 待解析的JWT令牌字符串
	 * @return Claims对象，包含JWT令牌中的载荷信息（如subject、issuer、expiration等）
	 */
	public Claims parseJwt(String jwt) {
		return jwtParser.parseSignedClaims(jwt)
				.getPayload();
	}

	/**
	 * 解析JWT令牌并获取其中的主题信息(用户ID)
	 *
	 * @param jwt JWT令牌字符串
	 * @return 返回JWT令牌中的主题(sub)字段值，如果解析失败则可能返回null
	 */
	public String parseJwtSubject(String jwt) {
		return parseJwt(jwt).getSubject();
	}

	/**
	 * 解析JWT令牌并将其转换为目标类型的对象
	 *
	 * @param <T>         目标类型泛型参数
	 * @param jwt         JWT令牌字符串
	 * @param targetClass 目标类型Class对象
	 * @return 转换后的目标类型对象
	 */
	public <T> T parseJwtT(String jwt, Class<T> targetClass) {
		return objectMapper.convertValue(parseJwt(jwt), targetClass);
	}

	@Override
	public void afterPropertiesSet() throws Exception {
		this.privateKey = getPrivateKey();
		this.jwtParser = getJwtParser();
	}

	private PrivateKey getPrivateKey() {
		try {
			final String privateKey = securityProperties.getJwt().getPrivateKey();
			final PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(Decoders.BASE64.decode(privateKey));

			return KeyFactory.getInstance("RSA")
					.generatePrivate(keySpec);
		} catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
			throw new BaseException("获取 JWT 私钥失败", e);
		}
	}

	private JwtParser getJwtParser() {
		try {
			final String publicKey = securityProperties.getJwt().getPublicKey();
			final X509EncodedKeySpec keySpec = new X509EncodedKeySpec(Decoders.BASE64.decode(publicKey));

			final PublicKey pk = KeyFactory.getInstance("RSA")
					.generatePublic(keySpec);

			return Jwts.parser()
					.verifyWith(pk)
					.build();
		} catch (InvalidKeySpecException | NoSuchAlgorithmException e) {
			throw new BaseException("获取 JWT 公钥失败", e);
		}
	}
}
