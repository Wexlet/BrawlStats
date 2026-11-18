package com.brawlstats.config;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


@WebListener
public class AppInitializer implements ServletContextListener {
    private static final Logger logger = LogManager.getLogger(AppInitializer.class);

    @Override
    public void contextInitialized(ServletContextEvent event) {
        try {
            Database.init();
            logger.info("База данных инициализирована");
        } catch (Exception e) {
            logger.error("Ошибка инициализации сервисов", e);
            throw new IllegalStateException(e);  // <-- чтобы Tomcat показал ошибку

        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        Database.close();
    }
}
