package service;

import dao.UsuarioDAO;
import model.Usuario;
import org.apache.commons.validator.routines.EmailValidator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

/**
 * Servicio de negocio para Usuario
 * Contiene validaciones y lógica de negocio
 * 
 * @author Pool
 */
public class UsuarioService {
    
    private static final Logger logger = LogManager.getLogger(UsuarioService.class);
    private final UsuarioDAO usuarioDAO;
    
    // Constantes para validaciones
    private static final int MIN_LONGITUD_USUARIO = 3;
    private static final int MAX_LONGITUD_USUARIO = 50;
    private static final int MIN_LONGITUD_CONTRASENA = 6;
    private static final int MIN_LONGITUD_NOMBRE = 2;
    private static final int MAX_LONGITUD_NOMBRE = 100;
    
    public UsuarioService() {
        this.usuarioDAO = new UsuarioDAO();
    }
    
    /**
     * Registra un nuevo usuario con validaciones completas
     * @param usuario Usuario a registrar
     * @return Mensaje de resultado (éxito o error)
     */
    public String registrarUsuario(Usuario usuario) {
        logger.info("=== INICIANDO REGISTRO DE USUARIO ===");
        logger.info("Usuario: " + usuario.getUsuario() + ", Nombre: " + usuario.getNombre());
        
        try {
            // Validar campos vacíos
            String validacionVacios = validarCamposVacios(usuario);
            if (validacionVacios != null) {
                logger.warn("Validación fallida: " + validacionVacios);
                return validacionVacios;
            }
            
            // Validar nombre de usuario
            String validacionUsuario = validarNombreUsuario(usuario.getUsuario());
            if (validacionUsuario != null) {
                logger.warn("Validación de usuario fallida: " + validacionUsuario);
                return validacionUsuario;
            }
            
            // Validar contraseña
            String validacionContrasena = validarContrasena(usuario.getContrasena());
            if (validacionContrasena != null) {
                logger.warn("Validación de contraseña fallida: " + validacionContrasena);
                return validacionContrasena;
            }
            
            // Validar nombre
            String validacionNombre = validarNombre(usuario.getNombre());
            if (validacionNombre != null) {
                logger.warn("Validación de nombre fallida: " + validacionNombre);
                return validacionNombre;
            }
            
            // Validar correo electrónico
            String validacionCorreo = validarCorreo(usuario.getCorreo());
            if (validacionCorreo != null) {
                logger.warn("Validación de correo fallida: " + validacionCorreo);
                return validacionCorreo;
            }
            
            // Validar género
            String validacionGenero = validarGenero(usuario.getGenero());
            if (validacionGenero != null) {
                logger.warn("Validación de género fallida: " + validacionGenero);
                return validacionGenero;
            }
            
            // Verificar si el usuario ya existe
            if (usuarioDAO.existeUsuario(usuario.getUsuario())) {
                String mensaje = "El nombre de usuario '" + usuario.getUsuario() + "' ya está registrado";
                logger.warn(mensaje);
                return mensaje;
            }
            
            // Verificar si el correo ya existe
            if (usuarioDAO.existeCorreo(usuario.getCorreo())) {
                String mensaje = "El correo electrónico '" + usuario.getCorreo() + "' ya está registrado";
                logger.warn(mensaje);
                return mensaje;
            }
            
            // Insertar usuario
            boolean resultado = usuarioDAO.insertar(usuario);
            
            if (resultado) {
                String mensaje = "Usuario registrado exitosamente: " + usuario.getUsuario();
                logger.info(mensaje);
                logger.info("=== REGISTRO COMPLETADO CON ÉXITO ===");
                return "SUCCESS";
            } else {
                String mensaje = "Error al registrar usuario en la base de datos";
                logger.error(mensaje);
                return mensaje;
            }
            
        } catch (Exception e) {
            String mensaje = "Error inesperado al registrar usuario: " + e.getMessage();
            logger.error(mensaje, e);
            return mensaje;
        }
    }
    
    /**
     * Elimina un usuario por su ID
     * @param idUsuario ID del usuario a eliminar
     * @return Mensaje de resultado
     */
    public String eliminarUsuario(Long idUsuario) {
        logger.info("=== INICIANDO ELIMINACIÓN DE USUARIO ===");
        logger.info("ID Usuario: " + idUsuario);
        
        try {
            if (idUsuario == null || idUsuario <= 0) {
                String mensaje = "ID de usuario inválido";
                logger.warn(mensaje);
                return mensaje;
            }
            
            // Verificar si existe el usuario
            Usuario usuario = usuarioDAO.obtenerPorId(idUsuario);
            if (usuario == null) {
                String mensaje = "No se encontró el usuario con ID: " + idUsuario;
                logger.warn(mensaje);
                return mensaje;
            }
            
            String nombreUsuario = usuario.getUsuario();
            
            // Eliminar usuario
            boolean resultado = usuarioDAO.eliminar(idUsuario);
            
            if (resultado) {
                String mensaje = "Usuario eliminado exitosamente: " + nombreUsuario;
                logger.info(mensaje);
                logger.info("=== ELIMINACIÓN COMPLETADA CON ÉXITO ===");
                return "SUCCESS";
            } else {
                String mensaje = "Error al eliminar usuario de la base de datos";
                logger.error(mensaje);
                return mensaje;
            }
            
        } catch (Exception e) {
            String mensaje = "Error inesperado al eliminar usuario: " + e.getMessage();
            logger.error(mensaje, e);
            return mensaje;
        }
    }
    
    /**
     * Lista todos los usuarios
     * @return Lista de usuarios
     */
    public List<Usuario> listarTodosUsuarios() {
        logger.debug("Listando todos los usuarios");
        return usuarioDAO.listarTodos();
    }
    
    // ========== MÉTODOS DE VALIDACIÓN ==========
    
    private String validarCamposVacios(Usuario usuario) {
        if (usuario.getUsuario() == null || usuario.getUsuario().trim().isEmpty()) {
            return "El campo 'Usuario' es obligatorio";
        }
        if (usuario.getContrasena() == null || usuario.getContrasena().trim().isEmpty()) {
            return "El campo 'Contraseña' es obligatorio";
        }
        if (usuario.getNombre() == null || usuario.getNombre().trim().isEmpty()) {
            return "El campo 'Nombre' es obligatorio";
        }
        if (usuario.getCorreo() == null || usuario.getCorreo().trim().isEmpty()) {
            return "El campo 'Correo' es obligatorio";
        }
        if (usuario.getGenero() == null || usuario.getGenero().trim().isEmpty()) {
            return "El campo 'Género' es obligatorio";
        }
        return null;
    }
    
    private String validarNombreUsuario(String usuario) {
        usuario = usuario.trim();
        
        if (usuario.length() < MIN_LONGITUD_USUARIO) {
            return "El usuario debe tener al menos " + MIN_LONGITUD_USUARIO + " caracteres";
        }
        
        if (usuario.length() > MAX_LONGITUD_USUARIO) {
            return "El usuario no puede exceder " + MAX_LONGITUD_USUARIO + " caracteres";
        }
        
        // Solo letras, números y guion bajo
        if (!usuario.matches("^[a-zA-Z0-9_]+$")) {
            return "El usuario solo puede contener letras, números y guion bajo";
        }
        
        return null;
    }
    
    private String validarContrasena(String contrasena) {
        if (contrasena.length() < MIN_LONGITUD_CONTRASENA) {
            return "La contraseña debe tener al menos " + MIN_LONGITUD_CONTRASENA + " caracteres";
        }
        
        // Verificar que contenga al menos una letra y un número
        boolean tieneLetra = contrasena.matches(".*[a-zA-Z].*");
        boolean tieneNumero = contrasena.matches(".*[0-9].*");
        
        if (!tieneLetra || !tieneNumero) {
            return "La contraseña debe contener al menos una letra y un número";
        }
        
        return null;
    }
    
    private String validarNombre(String nombre) {
        nombre = nombre.trim();
        
        if (nombre.length() < MIN_LONGITUD_NOMBRE) {
            return "El nombre debe tener al menos " + MIN_LONGITUD_NOMBRE + " caracteres";
        }
        
        if (nombre.length() > MAX_LONGITUD_NOMBRE) {
            return "El nombre no puede exceder " + MAX_LONGITUD_NOMBRE + " caracteres";
        }
        
        // Solo letras y espacios
        if (!nombre.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+$")) {
            return "El nombre solo puede contener letras y espacios";
        }
        
        return null;
    }
    
    private String validarCorreo(String correo) {
        correo = correo.trim();
        
        // Usar Apache Commons Validator para validar formato de email
        EmailValidator emailValidator = EmailValidator.getInstance();
        
        if (!emailValidator.isValid(correo)) {
            return "El formato del correo electrónico es inválido (ejemplo: usuario@dominio.com)";
        }
        
        return null;
    }
    
    private String validarGenero(String genero) {
        if (genero == null || genero.trim().isEmpty()) {
            return "Debe seleccionar un género";
        }
        
        // Validar que sea uno de los valores permitidos
        if (!genero.equals("Masculino") && !genero.equals("Femenino") && !genero.equals("Otro")) {
            return "Género inválido. Debe ser: Masculino, Femenino u Otro";
        }
        
        return null;
    }
}
