package at.modularsystems.homespot.util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class NumberUtil {

	private final static Logger logger = LogManager.getLogger(NumberUtil.class);

	
	public static Long toLong(String str) {
		Long ret = null;
		
		if (str == null) {
			return null;
		}
		
		try {
			ret = Long.parseLong(str);
		} catch (NumberFormatException e) {
			logger.debug("toLong: invalid number format: " + str);	
		}

		return ret;
	}
}
