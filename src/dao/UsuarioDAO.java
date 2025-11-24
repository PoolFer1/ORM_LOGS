package dao;

import model.Perfil;
import model.Usuario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import util.HibernateUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) para operaciones CRUD de Usuario
 * Usa Hibernate ORM para gestionar la persistencia
 * 
 * @author Pool
 */
public class UsuarioDAO {
    
    private static final Logger logger = LogManager.getLogger(UsuarioDAO.class);
    
    /**
     * Inserta un nuevo usuario con su perfil relacionado (relación OneToOne)
     * @param usuario Usuario a insertar
     * @return true si se insertó correctamente
     */
    public boolean insertar(Usuario usuario) {
        Transaction transaction = null;
        Session session = null;
        
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            
            logger.info("Intentando insertar usuario: " + usuario.getUsuario());
            
            // Crear perfil automáticamente para la relación OneToOne
            if (usuario.getPerfil() == null) {
                Perfil perfil = new Perfil();
                perfil.setBiografia("Usuario registrado: " + usuario.getNombre());
                usuario.setPerfil(perfil);
            }
            
            // Guardar usuario (el perfil se guarda en cascada por @OneToOne cascade)
            session.save(usuario);
            
            transaction.commit();
            
            logger.info("Usuario insertado exitosamente - ID: " + usuario.getId() 
                       + ", Usuario: " + usuario.getUsuario());
            logger.info("Perfil creado automáticamente - ID: " + usuario.getPerfil().getId());
            
            return true;
            
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
                logger.error("Transacción revertida debido a error");
            }
            
            logger.error("Error al insertar usuario: " + usuario.getUsuario(), e);
            
            // Identificar errores específicos
            if (e.getMessage().contains("unique constraint")) {
                logger.error("Error: Usuario o correo ya existe en la base de datos");
            } else if (e.getMessage().contains("connection")) {
                logger.error("Error de conexión a la base de datos Oracle");
            }
            
            return false;
            
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
    
    /**
     * Elimina un usuario por su ID (el perfil se elimina en cascada)
     * @param idUsuario ID del usuario a eliminar
     * @return true si se eliminó correctamente
     */
    public boolean eliminar(Long idUsuario) {
        Transaction transaction = null;
        Session session = null;
        
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            
            logger.info("Intentando eliminar usuario con ID: " + idUsuario);
            
            // Obtener usuario
            Usuario usuario = session.get(Usuario.class, idUsuario);
            
            if (usuario == null) {
                logger.warn("No se encontró usuario con ID: " + idUsuario);
                return false;
            }
            
            String nombreUsuario = usuario.getUsuario();
            
            // Eliminar usuario (el perfil se elimina automáticamente por cascade)
            session.delete(usuario);
            
            transaction.commit();
            
            logger.info("Usuario eliminado exitosamente - ID: " + idUsuario 
                       + ", Usuario: " + nombreUsuario);
            logger.info("Perfil eliminado automáticamente por relación en cascada");
            
            return true;
            
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
                logger.error("Transacción revertida debido a error");
            }
            
            logger.error("Error al eliminar usuario con ID: " + idUsuario, e);
            return false;
            
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
    
    /**
     * Obtiene un usuario por su ID
     * @param idUsuario ID del usuario
     * @return Usuario encontrado o null
     */
    public Usuario obtenerPorId(Long idUsuario) {
        Session session = null;
        
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            
            Usuario usuario = session.get(Usuario.class, idUsuario);
            
            if (usuario != null) {
                logger.debug("Usuario encontrado - ID: " + idUsuario + ", Usuario: " + usuario.getUsuario());
            } else {
                logger.debug("No se encontró usuario con ID: " + idUsuario);
            }
            
            return usuario;
            
        } catch (Exception e) {
            logger.error("Error al obtener usuario por ID: " + idUsuario, e);
            return null;
            
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
    
    /**
     * Lista todos los usuarios
     * @return Lista de usuarios
     */
    public List<Usuario> listarTodos() {
        Session session = null;
        
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            
            Query<Usuario> query = session.createQuery("FROM Usuario u ORDER BY u.fechaRegistro DESC", Usuario.class);
            List<Usuario> usuarios = query.list();
            
            logger.info("Se obtuvieron " + usuarios.size() + " usuarios de la base de datos");
            
            return usuarios;
            
        } catch (Exception e) {
            logger.error("Error al listar usuarios", e);
            return new ArrayList<>();
            
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
    
    /**
     * Verifica si existe un usuario con el nombre de usuario dado
     * @param usuario Nombre de usuario
     * @return true si existe
     */
    public boolean existeUsuario(String usuario) {
        Session session = null;
        
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            
            Query<Long> query = session.createQuery(
                "SELECT COUNT(u) FROM Usuario u WHERE u.usuario = :usuario", Long.class);
            query.setParameter("usuario", usuario);
            
            Long count = query.uniqueResult();
            return count != null && count > 0;
            
        } catch (Exception e) {
            logger.error("Error al verificar existencia de usuario: " + usuario, e);
            return false;
            
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
    
    /**
     * Verifica si existe un correo registrado
     * @param correo Correo electrónico
     * @return true si existe
     */
    public boolean existeCorreo(String correo) {
        Session session = null;
        
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            
            Query<Long> query = session.createQuery(
                "SELECT COUNT(u) FROM Usuario u WHERE u.correo = :correo", Long.class);
            query.setParameter("correo", correo);
            
            Long count = query.uniqueResult();
            return count != null && count > 0;
            
        } catch (Exception e) {
            logger.error("Error al verificar existencia de correo: " + correo, e);
            return false;
            
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
}
