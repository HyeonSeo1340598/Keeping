package com.ssafy.keeping.domain.auth.userinfo;

import com.ssafy.keeping.domain.auth.enums.AuthProvider;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GoogleOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private final DefaultOAuth2UserService delegate = new DefaultOAuth2UserService();

    @Override
    @SuppressWarnings("unchecked")
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User rawUser = delegate.loadUser(userRequest);

        Map<String, Object> attributes = rawUser.getAttributes();

        // 안전한 속성 추출 - 모든 것을 Object로 받아서 toString() 사용
        String email = extractStringAttribute(attributes, "email");
        String imgUrl = extractStringAttribute(attributes, "picture");
        String providerId = extractStringAttribute(attributes, "sub");

        AuthProvider provider = AuthProvider.GOOGLE;

        Map<String, Object> mapped = new HashMap<>();
        mapped.put("email", email);
        mapped.put("providerId", providerId);
        mapped.put("provider", provider);
        mapped.put("imgUrl", imgUrl);

        return new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                mapped,
                "providerId"
        );
    }

    private String extractStringAttribute(Map<String, Object> attributes, String key) {
        Object value = attributes.get(key);
        if (value == null) {
            return null;
        }
        // char[] 배열인 경우 처리
        if (value instanceof char[]) {
            return new String((char[]) value);
        }
        return value.toString();
    }
}
