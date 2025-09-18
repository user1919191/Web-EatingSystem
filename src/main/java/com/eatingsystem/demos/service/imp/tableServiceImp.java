package com.eatingsystem.demos.service.imp;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eatingsystem.demos.entry.dining;
import com.eatingsystem.demos.mapper.TableMapper;
import com.eatingsystem.demos.service.TableService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class tableServiceImp extends ServiceImpl<TableMapper, dining> implements TableService {

    private Map<String,String> tableCaoitaty = new HashMap<>();

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public int updateTableStatus(int tableid) {
        String tableCount = stringRedisTemplate.opsForValue().get(StrUtil.toString(tableid));
        Integer integer = Integer.getInteger(tableCount);
        if(integer == null){
            return 0;
        }
        if(integer < Integer.parseInt(tableCaoitaty.get(StrUtil.toString(tableid)))){
            stringRedisTemplate.opsForValue().set(StrUtil.toString(tableid),
                    stringRedisTemplate.opsForValue().get(StrUtil.toString(tableid))+1,30, TimeUnit.MINUTES);
            return integer;
        }
        else return 0;
    }

    @PostConstruct
    public void init(){
        List<dining> list = this.list();
        tableCaoitaty = list.stream().
                collect(Collectors.toMap(dining::getTableid, dining-> StrUtil.toString(dining.getTablecapacity())));
    }
}
