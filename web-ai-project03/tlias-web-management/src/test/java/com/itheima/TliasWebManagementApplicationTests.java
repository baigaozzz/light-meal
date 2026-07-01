package com.itheima;

import cn.hutool.core.io.FileUtil;
import com.google.gson.Gson;
import com.itheima.pojo.Result;
import com.itheima.utils.AliyunOSSOperator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import java.io.File;


@SpringBootTest
class TliasWebManagementApplicationTests {

    @Autowired
    private ApplicationContext applicationContext;//注入IOC容器
    @Autowired
    private AliyunOSSOperator aliyunOSSOperator;




    @Test
    public void TestScope(){
        for (int i = 0; i < 10; i++){
            Object deptController = applicationContext.getBean("deptController");
            System.out.println(deptController);

        }
    }

    @Test
    public void testUpload() throws Exception {
        File file = new File("C:\\Users\\admin\\Pictures\\Screenshots\\屏幕截图 2026-05-30 180739.png");
        String url = aliyunOSSOperator.upload(FileUtil.readBytes(file),"1.jpg");
        System.out.println(url);
    }
}
