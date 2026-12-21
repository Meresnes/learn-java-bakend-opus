package course.mdm;

import org.springframework.batch.core.configuration.annotation.*;
import org.springframework.batch.core.launch.support.SimpleJobLauncher;
import org.springframework.batch.core.repository.support.JobRepositoryFactoryBean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import javax.sql.DataSource;

public final class BatchRuntime {
    public final JdbcTemplate db;
    public final DataSourceTransactionManager tx;
    public final StepBuilderFactory steps;
    public final JobBuilderFactory jobs;
    public final SimpleJobLauncher launcher = new SimpleJobLauncher();
    public final org.springframework.batch.core.repository.JobRepository repository;

    public BatchRuntime(DataSource source) throws Exception {
        db = new JdbcTemplate(source);
        tx = new DataSourceTransactionManager(source);
        if (!db.queryForObject("select to_regclass('batch_job_instance') is not null", Boolean.class)) {
            new ResourceDatabasePopulator(new ClassPathResource(
                    "org/springframework/batch/core/schema-postgresql.sql")).execute(source);
        }
        var factory = new JobRepositoryFactoryBean();
        factory.setDataSource(source);
        factory.setTransactionManager(tx);
        factory.afterPropertiesSet();
        repository = factory.getObject();
        jobs = new JobBuilderFactory(repository);
        steps = new StepBuilderFactory(repository, tx);
        launcher.setJobRepository(repository);
        launcher.afterPropertiesSet();
    }
}
