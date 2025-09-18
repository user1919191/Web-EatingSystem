package Redis;

import org.springframework.data.redis.core.StringRedisTemplate;

import javax.annotation.Resource;

public class HyperLoglogDemo {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    public static void main(String[] args) {

    }
}
