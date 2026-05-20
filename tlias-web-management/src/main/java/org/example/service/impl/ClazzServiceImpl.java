package org.example.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.example.mapper.ClazzMapper;
import org.example.pojo.Clazz;
import org.example.pojo.ClazzQueryParam;
import org.example.pojo.Emp;
import org.example.pojo.PageResult;
import org.example.service.ClazzService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
public class ClazzServiceImpl implements ClazzService {
    //注入clazzMapper
    @Autowired
    private ClazzMapper clazzMapper;
    @Override
    public PageResult<Clazz> page(ClazzQueryParam clazzQueryParam) {

        //设置分页参数
        PageHelper.startPage(clazzQueryParam.getPage(),clazzQueryParam.getPageSize());

        //执行查询
        List<Clazz> clazzList = clazzMapper.list(clazzQueryParam);

        //如果：当前时间 > 结课时间：状态未 已结课。当前时间 < 开课时间：状态未 未开班。否则，就是 在读中。
        clazzList.forEach(clazz -> {
            if (clazz.getEndDate().isBefore(LocalDate.now())){
                clazz.setStatus("已结课");
            }
            else if (clazz.getBeginDate().isAfter(LocalDate.now())){
                clazz.setStatus("未开班");
            }
            else {
                clazz.setStatus("在读中");
            }
        });
        //解析查询结果并封装
        Page<Clazz> p = (Page<Clazz>) clazzList;
        return new PageResult<Clazz>(p.getTotal(),p.getResult());
    }

    @Override
    public void delete(Integer id) {
        clazzMapper.deleteById(id);
    }

    @Override
    public void add(Clazz clazz) {
        clazz.setCreateTime(java.time.LocalDateTime.now());
        clazz.setUpdateTime(java.time.LocalDateTime.now());
        clazzMapper.insert(clazz);
    }

    @Override
    public Clazz getById(Integer id) {
        return clazzMapper.getById(id);
    }

    @Override
    public List<Clazz> findAll() {
        return clazzMapper.findAll();
    }

    @Override
    public void update(Clazz clazz) {
        clazz.setUpdateTime(java.time.LocalDateTime.now());
        clazzMapper.update(clazz);
    }
}
