package cn.iocoder.yudao.module.spider.tools;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.BufferedReader;
import java.io.InputStreamReader;


/**
 * @author hy-yfd
 * @date 2024/10/10 9:58
 * 代码说明：
 *  1。执行外部py文件，测试可行。后续根据需求开发完善。
 */


@RestController
@RequestMapping("/spider")
public class TestPython {




    /**
     * 有参调用py方式 - 测试调用方式：
     * 外部浏览器打开：http://localhost:8080/spider/runPython?num1=1111&num2=2222
     * 如果在代码内部传递参数则，直接在代码中指定参数
     * int num1 = 5;
     * int num2 = 10;
     * ProcessBuilder pb = new ProcessBuilder("python3", "/path/to/myscript.py", String.valueOf(num1), String.valueOf(num2));
     * */
    @GetMapping("/runPython")
    public String runPythonScript(@RequestParam int num1, @RequestParam int num2) {
        try {
            ProcessBuilder pb = new ProcessBuilder("C:\\Users\\yfd\\AppData\\Local\\Programs\\Python\\Python313\\python.exe",
                    "D:\\temp\\1.py", String.valueOf(num1), String.valueOf(num2));
            Process process = pb.start();

            // 读取标准输出
            BufferedReader in = new BufferedReader(new InputStreamReader(process.getInputStream()));
            // 读取错误输出
            BufferedReader error = new BufferedReader(new InputStreamReader(process.getErrorStream()));

            StringBuilder output = new StringBuilder();
            StringBuilder errorOutput = new StringBuilder();

            String line;
            while ((line = in.readLine()) != null) {
                output.append(line);
            }

            // 检查是否有错误输出
            String errorLine;
            while ((errorLine = error.readLine()) != null) {
                errorOutput.append(errorLine);
            }

            // 等待脚本执行完毕
            process.waitFor();

            if (errorOutput.length() > 0) {
                return "Python脚本错误：" + errorOutput.toString();
            }

            return "Python执行结果：" + output.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "运行Python脚本时出错：" + e.getMessage();
        }
    }


    /**
     *  1。无参调用py文件方式

    @GetMapping("/runPython")
    public String runPythonScript() {
        try {
            ProcessBuilder pb = new ProcessBuilder("C:\\Users\\yfd\\AppData\\Local\\Programs\\Python\\Python313\\python.exe", "D:\\temp\\1.py");
            Process process = pb.start();

            // 读取标准输出
            BufferedReader in = new BufferedReader(new InputStreamReader(process.getInputStream()));
            // 读取错误输出
            BufferedReader error = new BufferedReader(new InputStreamReader(process.getErrorStream()));

            StringBuilder output = new StringBuilder();
            StringBuilder errorOutput = new StringBuilder();

            String line;
            while ((line = in.readLine()) != null) {
                output.append(line);
            }

            // 检查是否有错误输出
            String errorLine;
            while ((errorLine = error.readLine()) != null) {
                errorOutput.append(errorLine);
            }

            // 等待脚本执行完毕
            process.waitFor();

            if (errorOutput.length() > 0) {
                return "Python script error: " + errorOutput.toString();
            }

            return "Python execution result: " + output.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "Error running Python script: " + e.getMessage();
        }
    }
     */
}
