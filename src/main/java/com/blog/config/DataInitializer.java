package com.blog.config;

import com.blog.entity.Category;
import com.blog.repository.CategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 数据初始化器，应用启动后执行。
 * 若分类表为空，自动插入 4 个默认分类，保证博客首次运行即可使用。
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;

    public DataInitializer(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public void run(String... args) {
        if (categoryRepository.count() == 0) {
            String[][] defaults = {
                    {"Java", "Java SE、Spring、JVM 相关"},
                    {"前端", "HTML、CSS、JavaScript、框架"},
                    {"数据库", "MySQL、Redis、设计与优化"},
                    {"工具", "Git、Docker、IDE 与效率"},
            };
            for (String[] d : defaults) {
                Category cat = new Category();
                cat.setName(d[0]);
                cat.setDescription(d[1]);
                categoryRepository.save(cat);
            }
        }
    }
}
