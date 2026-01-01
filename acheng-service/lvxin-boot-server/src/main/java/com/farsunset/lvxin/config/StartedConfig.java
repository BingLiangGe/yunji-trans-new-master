package com.farsunset.lvxin.config;

import com.farsunset.lvxin.service.FileManagerService;
import com.farsunset.lvxin.service.ManagerService;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class StartedConfig implements ApplicationListener<ApplicationStartedEvent> {

    private final Logger LOGGER = LoggerFactory.getLogger(StartedConfig.class);

    @Resource
    private ManagerService managerService;

//    @Resource
//    private SQLiteDatabaseService<Organization, String> sqLiteOrgDatabaseService;
//
//    @Resource
//    private SQLiteDatabaseService<User, String> sqLiteUserDatabaseService;

    @Resource
    private FileManagerService localFileManagerService;

    @Value("#{'${sys.local.bucket.list}'.split('[|]')}")
    private final List<String> bucketList = new ArrayList<>();

    private void createLocalBuckets() {
        try {
            String bucketPath = localFileManagerService.getBaseBucketPath();
            File bucketDir = new File(bucketPath);
            FileUtils.forceMkdir(bucketDir);
            for (String bucket : bucketList) {
                FileUtils.forceMkdir(new File(bucketDir, bucket));
            }
        } catch (IOException e) {
            LOGGER.error("create local bucket error", e);
        }
    }

    @Override
    public void onApplicationEvent(@NonNull ApplicationStartedEvent event) {
        createLocalBuckets();
        managerService.insertDefaultManager();
//        sqLiteUserDatabaseService.initDatabase();
//        sqLiteOrgDatabaseService.initDatabase();
    }

}