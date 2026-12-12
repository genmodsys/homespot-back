package at.modularsystems.homespot;

import java.io.IOException;
import java.util.Properties;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.FileSystemResource;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class HomespotApplication {

	private final static Logger logger = LogManager.getLogger(HomespotApplication.class);
	
	private static boolean openBrowser = false;
	
	public static int maxImport = 20;
	public static boolean importTracks = false;
	public static String redirectionUrl = "http://127.0.0.1:4200";
	
	public static String corsAllow = "http://192.168.0.*:*,http;//127.0.0.1:4200";
	
	private static String startupUrl = "http://127.0.0.1:8080/sp/status";
	

	public static void main(String[] args) throws Exception {
		initFromConfig();
		
		SpringApplication.run(HomespotApplication.class, args);
	}
	
	private  static void initFromConfig() {
		
		FileSystemResource location = new FileSystemResource("conf.properties");
		
		Properties props = new Properties();
		
		try {
			
			if(location.exists()){
				props.load(location.getInputStream());	
			}
			
			redirectionUrl = props.getProperty("REDIRECTION_URL", "http://127.0.0.1:4200");
			logger.debug("REDIRECTION_URL: " + redirectionUrl);

			maxImport = Integer.valueOf(props.getProperty("MAX_IMPORT", "20"));
			logger.debug("MAX_IMPORT: " + maxImport);

			importTracks = Boolean.valueOf(props.getProperty("IMPORT_TRACKS", "false"));
			logger.debug("IMPORT_TRACKS: " + importTracks);

			corsAllow = props.getProperty("CORS_ALLOW", "http://192.168.0.*:*,http;//127.0.0.1:4200");
			logger.debug("CORS_ALLOW: " + corsAllow);

			openBrowser = Boolean.valueOf(props.getProperty("OPEN_BROWSER", "true"));
			logger.debug("OPEN_BROWSER: " + openBrowser);			
			
			startupUrl = props.getProperty("STARTUP_URL", "http://127.0.0.1:8080/sp/status");
			logger.debug("STARTUP_URL: " + startupUrl);
			
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	@EventListener(ApplicationReadyEvent.class)
	public void onApplicationReady() {
	    if (openBrowser) {
	        openBrowser();
	    }
	}

	private  void openBrowser() {
		if(openBrowser) {
			
			if(startupUrl.isEmpty()) return;
			
			String os = System.getProperty("os.name").toLowerCase();

	        try {
	            if (os.contains("win")) {
	                Runtime.getRuntime().exec("rundll32 url.dll,FileProtocolHandler " + startupUrl);
	            } else if (os.contains("mac")) {
	                Runtime.getRuntime().exec("open " + startupUrl);
	            } else {
	            	Runtime.getRuntime().exec(new String[] { "firefox", startupUrl });

//	                Runtime.getRuntime().exec("xdg-open " + startupUrl);
	            }
	        } catch (IOException e) {
				logger.debug("Failed to find browser. Open manually: " + startupUrl);
	        }
			
		}
		
	}


}
