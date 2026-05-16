package com.renjian.liuyingpu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.mybatis.spring.annotation.MapperScan;

@SpringBootApplication
@ConfigurationPropertiesScan
@MapperScan({
        "com.renjian.liuyingpu.template.mapper",
        "com.renjian.liuyingpu.learning.mapper",
        "com.renjian.liuyingpu.config.mapper",
        "com.renjian.liuyingpu.community.mapper",
        "com.renjian.liuyingpu.user.mapper",
        "com.renjian.liuyingpu.storage.mapper",
        "com.renjian.liuyingpu.exporting.mapper",
        "com.renjian.liuyingpu.auth.mapper",
        "com.renjian.liuyingpu.admin.mapper"
})
public class LiuyingpuApplication {

    public static void main(String[] args) {
        SpringApplication.run(LiuyingpuApplication.class, args);
    }
}
