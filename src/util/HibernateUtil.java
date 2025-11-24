package util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;
import org.hibernate.service.ServiceRegistry;

/**
 * Utilidad para gestionar la SessionFactory de Hibernate
 * Patrón Singleton para garantizar una única instancia
 * 
 * @author Pool
 */
public class HibernateUtil {
    
    private static final Logger logger = LogManager.getLogger(HibernateUtil.class);
    private static SessionFactory sessionFactory;
    private static ServiceRegistry serviceRegistry;
    
    // Constructor privado para evitar instanciación
    private HibernateUtil() {
    }
    
    /**
     * Construye la SessionFactory desde hibernate.cfg.xml
     */
    private static SessionFactory buildSessionFactory() {
        try {
            logger.info("Iniciando configuración de Hibernate...");
            
            // Crear configuración desde hibernate.cfg.xml
            Configuration configuration = new Configuration();
            configuration.configure("/hibernate.cfg.xml");  // Ruta desde classpath
            
            // IMPORTANTE: Registrar explícitamente las entidades
            configuration.addAnnotatedClass(model.Usuario.class);
            configuration.addAnnotatedClass(model.Perfil.class);
            
            logger.info("Archivo de configuración cargado correctamente");
            logger.info("Entidades registradas: Usuario, Perfil");
            
            // Crear ServiceRegistry
            serviceRegistry = new StandardServiceRegistryBuilder()
                    .applySettings(configuration.getProperties())
                    .build();
            
            logger.info("ServiceRegistry creado correctamente");
            
            // Crear SessionFactory
            SessionFactory factory = configuration.buildSessionFactory(serviceRegistry);
            
            logger.info("SessionFactory creada exitosamente");
            logger.info("Conexión a base de datos Oracle establecida: XEPDB1");
            
            return factory;
            
        } catch (Exception ex) {
            logger.error("Error al crear SessionFactory de Hibernate", ex);
            logger.error("Verifique: 1) Base de datos Oracle activa, 2) Credenciales correctas, 3) Tablas creadas con script SQL");
            
            if (serviceRegistry != null) {
                StandardServiceRegistryBuilder.destroy(serviceRegistry);
            }
            
            throw new ExceptionInInitializerError(ex);
        }
    }
    
    /**
     * Obtiene la SessionFactory (Singleton)
     * @return SessionFactory única
     */
    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null || sessionFactory.isClosed()) {
            synchronized (HibernateUtil.class) {
                if (sessionFactory == null || sessionFactory.isClosed()) {
                    sessionFactory = buildSessionFactory();
                }
            }
        }
        return sessionFactory;
    }
    
    /**
     * Cierra la SessionFactory y libera recursos
     */
    public static void shutdown() {
        logger.info("Cerrando SessionFactory de Hibernate...");
        
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
            logger.info("SessionFactory cerrada correctamente");
        }
        
        if (serviceRegistry != null) {
            StandardServiceRegistryBuilder.destroy(serviceRegistry);
            logger.info("ServiceRegistry destruido correctamente");
        }
    }
    
    /**
     * Verifica si la conexión está activa
     * @return true si está conectado
     */
    public static boolean isConnected() {
        try {
            return sessionFactory != null 
                   && !sessionFactory.isClosed() 
                   && sessionFactory.openSession() != null;
        } catch (Exception e) {
            logger.error("Error al verificar conexión", e);
            return false;
        }
    }
}
