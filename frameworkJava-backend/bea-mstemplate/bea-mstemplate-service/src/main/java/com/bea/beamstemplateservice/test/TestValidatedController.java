package com.bea.beamstemplateservice.test;

import com.bea.beamstemplateservice.domain.ValidationUserDTO;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/test/validated")
public class TestValidatedController {

    // requestBody 参数校验，校验失败抛 MethodArgumentNotValidException
    @PostMapping("/a1")
    public int a1(@RequestBody @Validated ValidationUserDTO userDto) {
        System.out.println(userDto);
        return 0;
    }

    // requestParam 参数校验（DTO 方式），校验失败抛 MethodArgumentNotValidException
    @GetMapping("/a2")
    public int a2(@Validated ValidationUserDTO userDto) {
        System.out.println(userDto);
        return 0;
    }

    // 参数平铺方式校验，校验失败抛 ConstraintViolationException
    @GetMapping("/a3")
    public int a3(@NotNull(message = "name 不可为空") String name,
                  @Min(value = 1, message = "最小不能小于1") int id) {
        System.out.println(name);
        System.out.println(id);
        return 0;
    }

    // pathVariable 参数校验，校验失败抛 ConstraintViolationException
    @GetMapping("/a4/{id}/{name}")
    public int a4(@Min(value = 1, message = "最小不能小于1") @PathVariable("id") Integer id,
                  @Size(min = 5, max = 10, message = "name长度不能少于5位，不能大于10位") @PathVariable("name") String name) {
        System.out.println(name);
        System.out.println(id);
        return 0;
    }
}
