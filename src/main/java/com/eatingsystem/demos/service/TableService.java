package com.eatingsystem.demos.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eatingsystem.demos.entry.dining;


public interface TableService extends IService<dining> {

    int updateTableStatus(int tableid);

}
