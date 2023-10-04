package dev.themobileapps.cp3.run;

import org.openxava.util.*;

/**
 * Execute this class to start the application.
 *
 * With OpenXava Studio/Eclipse: Right mouse button > Run As > Java Application
 */

public class cp3_backoffice {

	public static void main(String[] args) throws Exception {
//		DBServer.start("cp3_backoffice-db"); // To use your own database comment this line and configure src/main/webapp/META-INF/context.xml
		AppServer.run("cp3_backoffice"); // Use AppServer.run("") to run in root context
	}

}
