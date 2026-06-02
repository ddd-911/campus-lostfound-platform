package com.lostfound.vo;

import lombok.Data;

@Data
public class MatchVO {
    private Long lostId;
    private Long findId;
    private String lostName;
    private String findName;
    private String lostAddress;
    private String findAddress;
    private String matchRate;
    private String reason;
}
