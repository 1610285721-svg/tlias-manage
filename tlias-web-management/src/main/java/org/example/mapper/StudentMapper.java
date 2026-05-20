package org.example.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.example.pojo.Student;
import org.example.pojo.StudentQueryParam;

import java.util.List;

@Mapper
public interface StudentMapper {

    List<Student> list(StudentQueryParam studentQueryParam);

    void deleteByIds(List<Integer> ids);

    @Options(useGeneratedKeys = true, keyProperty = "id")
    @Insert("insert into student(name, no, gender, phone, degree, clazz_id, id_card, is_college, address, graduation_date, create_time, update_time) " +
            "values(#{name}, #{no}, #{gender}, #{phone}, #{degree}, #{clazzId}, #{idCard}, #{isCollege}, #{address}, #{graduationDate}, #{createTime}, #{updateTime})")
    void insert(Student student);

    Student getById(Integer id);

    void update(Student student);

    void updateViolation(@Param("id") Integer id, @Param("score") Short score);

    List<java.util.Map<String, Object>> countStudentDegreeData();

    List<java.util.Map<String, Object>> countStudentCountData();
}
