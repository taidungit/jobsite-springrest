package vn.dungmount.jobsite.config;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import vn.dungmount.jobsite.domain.Company;
import vn.dungmount.jobsite.domain.Job;
import vn.dungmount.jobsite.domain.Skill;
import vn.dungmount.jobsite.repository.CompanyRepository;
import vn.dungmount.jobsite.repository.JobRepository;
import vn.dungmount.jobsite.repository.SkillRepository;
import vn.dungmount.jobsite.util.constant.LevelEnum;

@Component
@Order(2)
public class DataSampleInitializer implements CommandLineRunner {

    private final SkillRepository skillRepository;
    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;

    public DataSampleInitializer(
            SkillRepository skillRepository,
            JobRepository jobRepository,
            CompanyRepository companyRepository) {
        this.skillRepository = skillRepository;
        this.jobRepository = jobRepository;
        this.companyRepository = companyRepository;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        System.out.println(">>> [DATA SEEDER] Checking Job & Skill sample data...");

        // 1. Chỉ sinh Skills nếu bảng skills chưa có dữ liệu
        List<Skill> allSkills = this.skillRepository.findAll();
        if (allSkills.isEmpty()) {
            System.out.println(">>> [DATA SEEDER] Seeding 30 Skills...");
            List<String> skillNames = Arrays.asList(
                    "Java", "Spring Boot", "Spring Security", "Hibernate / JPA", "MySQL",
                    "PostgreSQL", "MongoDB", "Redis", "Apache Kafka", "RabbitMQ",
                    "Docker", "Kubernetes", "AWS", "Google Cloud", "CI/CD",
                    "Node.js", "ExpressJS", "NestJS", "ReactJS", "Next.js",
                    "VueJS", "Angular", "TypeScript", "JavaScript", "Python",
                    "Django", "FastAPI", "Golang", "C# / .NET", "Microservices");

            List<Skill> newSkills = new ArrayList<>();
            for (String name : skillNames) {
                Skill s = new Skill();
                s.setName(name);
                s.setCreatedAt(Instant.now());
                s.setCreatedBy("SYSTEM_SEEDER");
                newSkills.add(s);
            }
            allSkills = this.skillRepository.saveAll(newSkills);
            System.out.println(">>> [DATA SEEDER] Seeded " + allSkills.size() + " skills successfully.");
        }

        // Tạo map tìm kiếm Skill theo tên để map chuẩn quan hệ với Job
        Map<String, Skill> skillMap = new HashMap<>();
        for (Skill s : allSkills) {
            skillMap.put(s.getName(), s);
        }

        // Lấy danh sách Company có sẵn trong DB (chính xác 10 công ty có sẵn trong DB)
        List<Company> existingCompanies = this.companyRepository.findAll();
        System.out.println(">>> [DATA SEEDER] Found " + existingCompanies.size() + " existing companies in database.");
        for (Company c : existingCompanies) {
            System.out.println("    - [Company ID: " + c.getId() + "] " + c.getName());
        }

        // 2. Chỉ sinh Jobs nếu số lượng job hiện tại < 1.000
        long currentJobCount = this.jobRepository.count();
        if (currentJobCount < 1000) {
            int targetTotal = 2000;
            int jobsToCreate = (int) (targetTotal - currentJobCount);
            System.out.println(">>> [DATA SEEDER] Current job count is " + currentJobCount
                    + ". Seeding " + jobsToCreate + " Jobs with proper Skill relationships...");

            // Định nghĩa các loại công việc cùng các skill thực tế liên quan
            Map<String, List<String>> jobRoles = new HashMap<>();
            jobRoles.put("Java Backend Engineer",
                    Arrays.asList("Java", "Spring Boot", "Spring Security", "Hibernate / JPA", "MySQL", "Redis", "Microservices"));
            jobRoles.put("Frontend Developer (React / Next.js)",
                    Arrays.asList("ReactJS", "Next.js", "TypeScript", "JavaScript"));
            jobRoles.put("Frontend Developer (Vue / Angular)",
                    Arrays.asList("VueJS", "Angular", "TypeScript", "JavaScript"));
            jobRoles.put("NodeJS / NestJS Backend Developer",
                    Arrays.asList("Node.js", "NestJS", "ExpressJS", "TypeScript", "MongoDB", "Redis"));
            jobRoles.put("DevOps & Cloud Engineer",
                    Arrays.asList("Docker", "Kubernetes", "AWS", "Google Cloud", "CI/CD"));
            jobRoles.put("Golang High-Performance Backend Engineer",
                    Arrays.asList("Golang", "Docker", "Redis", "Apache Kafka", "PostgreSQL", "Microservices"));
            jobRoles.put("Python & Data Backend Developer",
                    Arrays.asList("Python", "FastAPI", "Django", "PostgreSQL", "RabbitMQ"));
            jobRoles.put("Fullstack Developer (Java + React)",
                    Arrays.asList("Java", "Spring Boot", "ReactJS", "TypeScript", "MySQL"));
            jobRoles.put(".NET Core Backend Engineer",
                    Arrays.asList("C# / .NET", "MySQL", "Redis", "Docker"));

            List<String> roleKeys = new ArrayList<>(jobRoles.keySet());
            List<String> locations = Arrays.asList(
                    "Hà Nội", "TP. Hồ Chí Minh", "Đà Nẵng", "Cần Thơ", "Remote", "Hybrid (Hà Nội)", "Hybrid (TP.HCM)");

            LevelEnum[] levels = LevelEnum.values();
            Random random = new Random();

            List<Job> batchJobs = new ArrayList<>();
            int savedCount = 0;

            for (int i = 1; i <= jobsToCreate; i++) {
                Job job = new Job();
                String role = roleKeys.get(random.nextInt(roleKeys.size()));
                job.setName(role + " #" + (currentJobCount + i));
                job.setLocation(locations.get(random.nextInt(locations.size())));

                // Lương từ 12M -> 65M
                double salary = 12000000 + (random.nextInt(54) * 1000000);
                job.setSalary(salary);
                job.setQuantity(random.nextInt(6) + 1);
                job.setLevel(levels[random.nextInt(levels.length)]);
                job.setActive(true);

                Instant now = Instant.now();
                job.setStartDate(now.minus(Duration.ofDays(random.nextInt(30))));
                job.setEndDate(now.plus(Duration.ofDays(random.nextInt(60) + 15)));
                job.setCreatedAt(now);
                job.setCreatedBy("SYSTEM_SEEDER");

                job.setDescription(
                        "<h3>Mô tả công việc</h3>"
                                + "<ul>"
                                + "<li>Phát triển các tính năng và module cho dự án " + role + ".</li>"
                                + "<li>Tham gia thiết kế hệ thống, tối ưu hóa câu truy vấn và xử lý dữ liệu lớn.</li>"
                                + "<li>Phối hợp cùng các thành viên trong team để đảm bảo tiến độ và chất lượng.</li>"
                                + "</ul>"
                                + "<h3>Yêu cầu ứng viên</h3>"
                                + "<ul>"
                                + "<li>Có kiến thức vững chắc về các công nghệ liên quan.</li>"
                                + "<li>Tư duy giải quyết vấn đề tốt, trách nhiệm cao trong công việc.</li>"
                                + "</ul>");

                // Gán Company từ 10 công ty có sẵn trong DB (chia đều các jobs cho 10 công ty)
                if (!existingCompanies.isEmpty()) {
                    Company assignedCompany = existingCompanies.get((int) ((currentJobCount + i - 1) % existingCompanies.size()));
                    job.setCompany(assignedCompany);
                }

                // Gán đúng mối quan hệ Many-to-Many giữa Job và Skill (job_skill)
                List<String> relatedSkillNames = new ArrayList<>(jobRoles.get(role));
                Collections.shuffle(relatedSkillNames);
                int countToPick = Math.min(relatedSkillNames.size(), random.nextInt(3) + 2); // Chọn 2 đến 4 skill phù hợp

                List<Skill> matchedSkills = relatedSkillNames.subList(0, countToPick).stream()
                        .map(skillMap::get)
                        .filter(s -> s != null)
                        .collect(Collectors.toList());

                // Gán list skills đã có ID từ DB vào Job -> Hibernate sẽ tự động insert vào bảng trung gian job_skill
                job.setSkills(matchedSkills);

                batchJobs.add(job);

                // Lưu theo batch 200 bản ghi để tối ưu hiệu năng và bộ nhớ
                if (batchJobs.size() == 200 || i == jobsToCreate) {
                    this.jobRepository.saveAll(batchJobs);
                    savedCount += batchJobs.size();
                    batchJobs.clear();
                    System.out.println(">>> [DATA SEEDER] Saved " + savedCount + " / " + jobsToCreate + " jobs (with skills mapped)...");
                }
            }

            System.out.println(">>> [DATA SEEDER] COMPLETED! Total jobs in database: " + this.jobRepository.count());
        } else {
            System.out.println(">>> [DATA SEEDER] Database already has " + currentJobCount + " jobs. Skipping job seeding.");
        }
    }
}
