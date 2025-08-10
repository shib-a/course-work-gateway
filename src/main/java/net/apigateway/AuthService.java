package net.apigateway;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import net.apigateway.security.Roles;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.util.AntPathMatcher;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final RedisTemplate<String, Map<String, List<Roles>>> redisTemplate;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();
    private final String URL_KEY = "access_urls";
    private volatile Map<String, List<Roles>> urlsAndRoles;
    private List<String> urlPatterns;
    @PostConstruct
    public void init(){
        var tempMap = new HashMap<String, List<Roles>>();
        tempMap.put("/api/public/**", List.of());
        tempMap.put("/api/private/**", List.of(Roles.USER, Roles.ADMIN));
        tempMap.put("/auth/register", List.of());
        tempMap.put("/auth/login", List.of());
        redisTemplate.opsForValue().set(URL_KEY, tempMap);
        urlsAndRoles = redisTemplate.opsForValue().get(URL_KEY);
        urlPatterns = urlsAndRoles.keySet().stream().sorted((keyOne, keyTwo) -> keyTwo.length() - keyOne.length()).collect(Collectors.toList());
    }
    @Scheduled
    public void fetchUrlsAndRoles(){
        Map<String, List<Roles>> fetchedUrls = redisTemplate.opsForValue().get(URL_KEY);
        urlsAndRoles = fetchedUrls;
    }
    public boolean canAccess(ServletRequest request, ServletResponse response){
        HttpServletRequest httpRequset = (HttpServletRequest) request;
        String requestUrl = httpRequset.getRequestURL().toString();
        var hasMatches = urlPatterns.stream().filter(pattern -> pathMatcher.match(pattern, requestUrl)).limit(1).toList();
        if (!hasMatches.isEmpty()){
            List<Roles> neededRoles = urlsAndRoles.get(hasMatches.get(0));
            if (neededRoles.isEmpty()){
                return true;
            }

            return false;
        }
        return false;
    }
}
