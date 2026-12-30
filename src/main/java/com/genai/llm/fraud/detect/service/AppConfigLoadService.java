/*
package com.genai.llm.fraud.detect.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

@Service
public class AppConfigLoadService 
{	
	@Autowired
	private VectorDataStoreService vectorDataSvc;
	
	*/
/*
	 * On application startup - load default context to vector DB
	 *//*

	@PostConstruct
	public void loadOnStartup() 
	{	
		System.out.println("\n---- started initial context load on startup");
		
		//load app config data
		String currentDir = System.getProperty("user.dir");
		String appPropertiesPath = currentDir + "\\"+ "\\src\\main\\resources\\application.properties";		
		String vectorDbName = new FileUtilsService().extractFields("vector.db.name", appPropertiesPath);
		
		//load training/context data
		String trainingDataReload = new FileUtilsService().extractFields("training.data.reload", appPropertiesPath);
		String trainingDataCreditcardFraudDetect = new FileUtilsService().extractFields("training.data.creditcard.fraud.detect", appPropertiesPath);		
		String resoucePath = currentDir + "\\"+ trainingDataCreditcardFraudDetect;
		
		if("Y".equals(trainingDataReload))
		{
			vectorDataSvc.load(resoucePath, vectorDbName);
		}
		
		System.out.println("---- completed initial context load on startup");
	}		
}*/

package com.genai.llm.fraud.detect.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

@Service
public class AppConfigLoadService implements ApplicationRunner {

    private final VectorDataStoreService vectorDataSvc;
    private final ResourceLoader resourceLoader;

    public AppConfigLoadService(VectorDataStoreService vectorDataSvc,
                                ResourceLoader resourceLoader) {
        this.vectorDataSvc = vectorDataSvc;
        this.resourceLoader = resourceLoader;
    }

    @Value("${vector.db.name:chroma}")
    private String vectorDbName;

    @Value("${training.data.reload:N}")
    private String trainingDataReload;

    /**
     * IMPORTANT:
     * Put your training file under: src/main/resources/training-docs/
     * Example: src/main/resources/training-docs/creditcard-txn-fraud-train-set-2.txt
     */
    @Value("${training.data.creditcard.fraud.detect:classpath:training-docs/creditcard-txn-fraud-train-set-2.txt}")
    private String trainingDataPath;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        System.out.println("\n---- started initial context load on startup");

        if (!"Y".equalsIgnoreCase(trainingDataReload)) {
            System.out.println("---- training.data.reload != Y, skipping vector load");
            return;
        }

        Resource resource = resourceLoader.getResource(trainingDataPath);

        if (!resource.exists()) {
            throw new IllegalStateException(
                    "Training file not found: " + trainingDataPath +
                            "\nFix: place it in src/main/resources/training-docs/ OR update property training.data.creditcard.fraud.detect"
            );
        }

        String resolvedPath = resource.getFile().getAbsolutePath(); // works when running from IDE
        System.out.println("---- vector db       : " + vectorDbName);
        System.out.println("---- training source : " + resolvedPath);

        vectorDataSvc.load(resolvedPath, vectorDbName);
        System.out.println("---- completed initial context load on startup");
    }
}

