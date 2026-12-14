package vn.dungmount.jobsite.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import vn.dungmount.jobsite.domain.Job;
import vn.dungmount.jobsite.domain.Skill;
import vn.dungmount.jobsite.domain.response.ResultPaginationDTO;
import vn.dungmount.jobsite.domain.response.job.ResCreateJobDTO;
import vn.dungmount.jobsite.domain.response.job.ResJobDTO;
import vn.dungmount.jobsite.domain.response.job.ResUpdateJobDTO;
import vn.dungmount.jobsite.repository.JobRepository;
import vn.dungmount.jobsite.repository.SkillRepository;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final SkillRepository skillRepository;

    public JobService(JobRepository jobRepository, SkillRepository skillRepository) {
        this.jobRepository = jobRepository;
        this.skillRepository = skillRepository;
    }

    public Optional<Job> fetchJobById(Long id) {
        return this.jobRepository.findById(id);
    }

    @Cacheable(value = "job", key = "#id", unless = "#result == null")
    public ResJobDTO fetchJobDTOById(Long id) {
        return this.jobRepository.findById(id)
                .map(this::convertToResJobDTO)
                .orElse(null);
    }

    @CacheEvict(value = "jobs_v2", allEntries = true)
    public ResCreateJobDTO createJob(Job job) {
        // check skills
        if (job.getSkills() != null) {
            List<Long> reqSkills = job.getSkills()
                    .stream().map(x -> x.getId())
                    .collect(Collectors.toList());

            List<Skill> dbSkills = this.skillRepository.findByIdIn(reqSkills);
            job.setSkills(dbSkills);
        }
        Job currentJob = this.jobRepository.save(job);
        // convert response
        ResCreateJobDTO dto = new ResCreateJobDTO();
        dto.setId(currentJob.getId());
        dto.setName(currentJob.getName());
        dto.setSalary(currentJob.getSalary());
        dto.setQuantity(currentJob.getQuantity());
        dto.setLocation(currentJob.getLocation());
        dto.setLevel(currentJob.getLevel());
        dto.setStartDate(currentJob.getStartDate());
        dto.setEndDate(currentJob.getEndDate());
        dto.setActive(currentJob.isActive());
        dto.setCreatedAt(currentJob.getCreatedAt());
        dto.setCreatedBy(currentJob.getCreatedBy());

        if (currentJob.getSkills() != null) {
            List<String> skills = currentJob.getSkills()
                    .stream().map(item -> item.getName())
                    .collect(Collectors.toList());
            dto.setSkills(skills);
        }

        return dto;

    }

    @Caching(evict = {
            @CacheEvict(value = "jobs_v2", allEntries = true),
            @CacheEvict(value = "job", key = "#job.id")
    })
    public ResUpdateJobDTO updateJob(Job job) {
        // check skills
        if (job.getSkills() != null) {
            List<Long> reqSkills = job.getSkills()
                    .stream().map(x -> x.getId())
                    .collect(Collectors.toList());

            List<Skill> dbSkills = this.skillRepository.findByIdIn(reqSkills);
            job.setSkills(dbSkills);
        }
        Job currentJob = this.jobRepository.save(job);
        // convert response
        ResUpdateJobDTO dto = new ResUpdateJobDTO();
        dto.setId(currentJob.getId());
        dto.setName(currentJob.getName());
        dto.setSalary(currentJob.getSalary());
        dto.setQuantity(currentJob.getQuantity());
        dto.setLocation(currentJob.getLocation());
        dto.setLevel(currentJob.getLevel());
        dto.setStartDate(currentJob.getStartDate());
        dto.setEndDate(currentJob.getEndDate());
        dto.setActive(currentJob.isActive());
        dto.setUpdatedAt(currentJob.getUpdatedAt());
        dto.setUpdatedBy(currentJob.getUpdatedBy());

        if (currentJob.getSkills() != null) {
            List<String> skills = currentJob.getSkills()
                    .stream().map(item -> item.getName())
                    .collect(Collectors.toList());
            dto.setSkills(skills);
        }

        return dto;
    }

    @org.springframework.transaction.annotation.Transactional
    @Caching(evict = {
            @CacheEvict(value = "jobs_v2", allEntries = true),
            @CacheEvict(value = "job", key = "#id")
    })
    public void deleteJobById(Long id) {
        this.jobRepository.deleteById(id);
    }

    public ResJobDTO convertToResJobDTO(Job job) {
        ResJobDTO dto = new ResJobDTO();
        dto.setId(job.getId());
        dto.setName(job.getName());
        dto.setLocation(job.getLocation());
        dto.setSalary(job.getSalary());
        dto.setQuantity(job.getQuantity());
        dto.setLevel(job.getLevel());
        dto.setStartDate(job.getStartDate());
        dto.setEndDate(job.getEndDate());
        dto.setActive(job.isActive());
        dto.setDescription(job.getDescription());
        dto.setCreatedAt(job.getCreatedAt());
        dto.setUpdatedAt(job.getUpdatedAt());
        dto.setCreatedBy(job.getCreatedBy());
        dto.setUpdatedBy(job.getUpdatedBy());

        if (job.getCompany() != null) {
            dto.setCompany(new ResJobDTO.CompanyJob(
                    job.getCompany().getId(),
                    job.getCompany().getName(),
                    job.getCompany().getLogo()));
        }

        if (job.getSkills() != null) {
            List<ResJobDTO.SkillJob> skillDTOs = job.getSkills().stream()
                    .map(s -> new ResJobDTO.SkillJob(s.getId(), s.getName()))
                    .collect(Collectors.toList());
            dto.setSkills(skillDTOs);
        }

        return dto;
    }

    @Cacheable(value = "jobs_v2", key = "'filter_' + (#filter == null ? '' : #filter) + '_page_' + #page.pageNumber + '_size_' + #page.pageSize + '_sort_' + #page.sort.toString()")
    public ResultPaginationDTO getAllJobs(Specification<Job> spec, Pageable page, String filter) {
        Page<Job> pageJob = this.jobRepository.findAll(spec, page);
        ResultPaginationDTO rs = new ResultPaginationDTO();
        ResultPaginationDTO.Meta mt = new ResultPaginationDTO.Meta();
        mt.setPage(page.getPageNumber() + 1);
        mt.setPageSize(page.getPageSize());
        mt.setPages(pageJob.getTotalPages());
        mt.setTotal(pageJob.getTotalElements());
        rs.setMeta(mt);

        List<ResJobDTO> listJobDTO = pageJob.getContent()
                .stream()
                .map(this::convertToResJobDTO)
                .collect(Collectors.toCollection(ArrayList::new));

        rs.setResult(listJobDTO);
        return rs;
    }
}
