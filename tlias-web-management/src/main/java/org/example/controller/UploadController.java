package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.pojo.Result;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Slf4j
@RestController
public class UploadController {

    @PostMapping("/upload")
    public Result upload(String name, Integer age, MultipartFile file) throws IOException {

        log.info("上传文件，参数：name={},age={},file={}",name,age,file);
        //原始文件名
        String originalFilename = file.getOriginalFilename();

        //新文件名
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String newFileName = UUID.randomUUID().toString()+extension;

        file.transferTo(new File("D:/images/"+newFileName));
        return Result.success("https://cn.bing.com/images/search?view=detailV2&ccid=lJ9J94jt&id=0E8CD56686AB981E23BE49A4782AA1E47E294274&thid=OIP.lJ9J94jtaaiSu1VvMNDp6wHaE8&mediaurl=https%3a%2f%2fimg.shetu66.com%2f2023%2f04%2f04%2f1680590478322274.jpg&exph=683&expw=1024&q=%e5%9b%be%e7%89%87&mode=overlay&FORM=IQFRBA&ck=CB32D25292D0C47E436D99A76F20D9FA&selectedIndex=0&idpp=serp");
    }
}
