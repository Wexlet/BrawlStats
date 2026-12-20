package com.brawlstats.config;

import com.brawlstats.repository.BattleRepository;
import com.brawlstats.repository.PlayerRepository;
import com.brawlstats.repository.UserRepository;
import com.brawlstats.service.AuthService;
import com.brawlstats.service.BrawlApiService;
import com.brawlstats.service.PlayerService;
import com.brawlstats.service.RecentService;
import jakarta.servlet.ServletContext;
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

            ServletContext context = event.getServletContext();

            UserRepository userRepo = new UserRepository();
            PlayerRepository playerRepo = new PlayerRepository();
            BattleRepository battleRepo = new BattleRepository();

            context.setAttribute("userRepository", userRepo);
            context.setAttribute("playerRepository", playerRepo);
            context.setAttribute("battleRepository", battleRepo);

            BrawlApiService api = new BrawlApiService();
            context.setAttribute("brawlApiService", api);
            context.setAttribute("authService", new AuthService(userRepo));
            context.setAttribute("recentService", new RecentService(userRepo, playerRepo));
            context.setAttribute("playerService", new PlayerService(playerRepo, battleRepo, api));

            logger.info("База данных инициализирована, сервисы зарегистрированы");
        } catch (Exception e) {
            logger.error("Ошибка инициализации сервисов", e);
            throw new IllegalStateException(e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {

        Database.close();
    }
}