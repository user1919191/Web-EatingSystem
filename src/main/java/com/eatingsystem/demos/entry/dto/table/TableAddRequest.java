package com.eatingsystem.demos.entry.dto.table;

import lombok.Data;

@Data
public class TableAddRequest {
    private String tableid;
    private int tablestatus;
    private int tablecapacity;
}
