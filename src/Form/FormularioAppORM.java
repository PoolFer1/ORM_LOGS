/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Form;

import model.Usuario;
import service.UsuarioService;
import util.HibernateUtil;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Formulario principal de la aplicación ORM
 * @author Pool
 */
public class FormularioAppORM extends javax.swing.JFrame {

    private static final Logger logger = LogManager.getLogger(FormularioAppORM.class);
    private UsuarioService usuarioService;
    private DefaultTableModel modeloTabla;

    /**
     * Creates new form FormularioAppORM
     */
    public FormularioAppORM() {
        initComponents();
        inicializarComponentes();
    }
    
    /**
     * Inicializa componentes adicionales
     */
    private void inicializarComponentes() {
        usuarioService = new UsuarioService();
        
        // Configurar ComboBox de género
        generoo_combo.removeAllItems();
        generoo_combo.addItem("Masculino");
        generoo_combo.addItem("Femenino");
        generoo_combo.addItem("Otro");
        
        // Configurar tabla
        configurarTabla();
        
        // Cargar datos iniciales
        cargarDatosTabla();
        
        // Centrar ventana
        this.setLocationRelativeTo(null);
        
        logger.info("Formulario inicializado correctamente");
    }
    
    /**
     * Configura las columnas de la tabla
     */
    private void configurarTabla() {
        String[] columnas = {"ID", "Usuario", "Nombre", "Correo", "Género", "Fecha Registro"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Tabla no editable
            }
        };
        Tabla_usuario.setModel(modeloTabla);
        
        // Ajustar ancho de columnas
        Tabla_usuario.getColumnModel().getColumn(0).setPreferredWidth(40);
        Tabla_usuario.getColumnModel().getColumn(1).setPreferredWidth(100);
        Tabla_usuario.getColumnModel().getColumn(2).setPreferredWidth(150);
        Tabla_usuario.getColumnModel().getColumn(3).setPreferredWidth(150);
        Tabla_usuario.getColumnModel().getColumn(4).setPreferredWidth(80);
        Tabla_usuario.getColumnModel().getColumn(5).setPreferredWidth(120);
    }
    
    /**
     * Carga los datos de la BD a la tabla
     */
    private void cargarDatosTabla() {
        try {
            // Limpiar tabla
            modeloTabla.setRowCount(0);
            
            // Obtener usuarios
            List<Usuario> usuarios = usuarioService.listarTodosUsuarios();
            
            // Agregar a la tabla
            for (Usuario u : usuarios) {
                Object[] fila = {
                    u.getId(),
                    u.getUsuario(),
                    u.getNombre(),
                    u.getCorreo(),
                    u.getGenero(),
                    u.getFechaRegistro() != null ? 
                        new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(u.getFechaRegistro()) : ""
                };
                modeloTabla.addRow(fila);
            }
            
            logger.debug("Tabla cargada con " + usuarios.size() + " registros");
            
        } catch (Exception e) {
            logger.error("Error al cargar datos en la tabla", e);
            JOptionPane.showMessageDialog(this, 
                "Error al cargar datos: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Limpia los campos del formulario
     */
    private void limpiarCampos() {
        usuario_input.setText("");
        contrasena_input.setText("");
        nombre_input.setText("");
        correo_input.setText("");
        generoo_combo.setSelectedIndex(0);
        usuario_input.requestFocus();
    }
    
    /**
     * Maneja el evento de insertar usuario
     */
    private void insertarUsuario() {
        try {
            // Obtener datos del formulario
            String usuario = usuario_input.getText().trim();
            String contrasena = contrasena_input.getText().trim();
            String nombre = nombre_input.getText().trim();
            String correo = correo_input.getText().trim();
            String genero = (String) generoo_combo.getSelectedItem();
            
            // Crear objeto Usuario
            Usuario nuevoUsuario = new Usuario(usuario, contrasena, nombre, correo, genero);
            
            // Registrar usuario
            String resultado = usuarioService.registrarUsuario(nuevoUsuario);
            
            if ("SUCCESS".equals(resultado)) {
                JOptionPane.showMessageDialog(this, 
                    "Usuario registrado exitosamente", 
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
                
                limpiarCampos();
                cargarDatosTabla();
            } else {
                JOptionPane.showMessageDialog(this, 
                    resultado, 
                    "Error de Validación", JOptionPane.WARNING_MESSAGE);
            }
            
        } catch (Exception e) {
            logger.error("Error al insertar usuario", e);
            JOptionPane.showMessageDialog(this, 
                "Error inesperado: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Maneja el evento de eliminar usuario
     */
    private void eliminarUsuario() {
        try {
            int filaSeleccionada = Tabla_usuario.getSelectedRow();
            
            if (filaSeleccionada == -1) {
                JOptionPane.showMessageDialog(this, 
                    "Por favor, seleccione un usuario de la tabla", 
                    "Advertencia", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Obtener ID del usuario seleccionado
            Long idUsuario = (Long) modeloTabla.getValueAt(filaSeleccionada, 0);
            String nombreUsuario = (String) modeloTabla.getValueAt(filaSeleccionada, 1);
            
            // Confirmar eliminación
            int confirmacion = JOptionPane.showConfirmDialog(this, 
                "¿Está seguro de eliminar el usuario '" + nombreUsuario + "'?\n" +
                "Esta acción también eliminará el perfil relacionado.", 
                "Confirmar Eliminación", 
                JOptionPane.YES_NO_OPTION, 
                JOptionPane.QUESTION_MESSAGE);
            
            if (confirmacion == JOptionPane.YES_OPTION) {
                String resultado = usuarioService.eliminarUsuario(idUsuario);
                
                if ("SUCCESS".equals(resultado)) {
                    JOptionPane.showMessageDialog(this, 
                        "Usuario eliminado exitosamente", 
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    
                    cargarDatosTabla();
                } else {
                    JOptionPane.showMessageDialog(this, 
                        resultado, 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
            
        } catch (Exception e) {
            logger.error("Error al eliminar usuario", e);
            JOptionPane.showMessageDialog(this, 
                "Error inesperado: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Cierra correctamente la aplicación y Hibernate
     */
    private void cerrarAplicacion() {
        try {
            logger.info("Cerrando aplicación...");
            
            // Cerrar Hibernate SessionFactory
            if (HibernateUtil.getSessionFactory() != null) {
                HibernateUtil.shutdown();
                logger.info("SessionFactory de Hibernate cerrado correctamente");
            }
            
            // Cerrar Log4j2 para escribir el XML completo
            LogManager.shutdown();
            
            logger.info("Aplicación cerrada exitosamente");
            System.exit(0);
            
        } catch (Exception e) {
            logger.error("Error al cerrar la aplicación", e);
            System.exit(1);
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        usuario_input = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        contrasena_input = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        nombre_input = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        generoo_combo = new javax.swing.JComboBox<>();
        insertar_boton = new javax.swing.JButton();
        borrar_boton = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        Tabla_usuario = new javax.swing.JTable();
        jLabel6 = new javax.swing.JLabel();
        correo_input = new javax.swing.JTextField();
        Salir = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("Registro Usuario");

        jLabel2.setText("Usuario");

        usuario_input.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                usuario_inputActionPerformed(evt);
            }
        });

        jLabel3.setText("Contraseña");

        jLabel4.setText("Nombre");

        nombre_input.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                nombre_inputActionPerformed(evt);
            }
        });

        jLabel5.setText("Correo");

        generoo_combo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        insertar_boton.setText("Insertar");
        insertar_boton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                insertar_botonActionPerformed(evt);
            }
        });

        borrar_boton.setText("Eliminar");
        borrar_boton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                borrar_botonActionPerformed(evt);
            }
        });

        Tabla_usuario.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(Tabla_usuario);

        jLabel6.setText("Género");

        Salir.setText("Salir");
        Salir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                SalirActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(137, 137, 137)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(89, 89, 89)
                        .addComponent(insertar_boton)
                        .addGap(166, 166, 166)
                        .addComponent(borrar_boton))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(34, 34, 34)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel6)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 274, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel2)
                                    .addComponent(jLabel3)
                                    .addComponent(jLabel4)
                                    .addComponent(jLabel5))
                                .addGap(106, 106, 106)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(correo_input, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(contrasena_input, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(usuario_input, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(nombre_input, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(generoo_combo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))))
                .addGap(22, 42, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(Salir)
                .addGap(18, 18, 18))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(usuario_input, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3)
                    .addComponent(contrasena_input, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(nombre_input, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(84, 84, 84)
                        .addComponent(borrar_boton)
                        .addGap(15, 15, 15)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(9, 9, 9)
                                .addComponent(jLabel5))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addComponent(correo_input, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6)
                            .addComponent(generoo_combo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(8, 8, 8)
                        .addComponent(insertar_boton)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(Salir)
                .addGap(20, 20, 20))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void usuario_inputActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_usuario_inputActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_usuario_inputActionPerformed

    private void nombre_inputActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_nombre_inputActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_nombre_inputActionPerformed

    private void insertar_botonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_insertar_botonActionPerformed
        insertarUsuario();
    }//GEN-LAST:event_insertar_botonActionPerformed

    private void borrar_botonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_borrar_botonActionPerformed
        eliminarUsuario();
    }//GEN-LAST:event_borrar_botonActionPerformed

    private void SalirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SalirActionPerformed
        cerrarAplicacion();
    }//GEN-LAST:event_SalirActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(FormularioAppORM.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(FormularioAppORM.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(FormularioAppORM.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(FormularioAppORM.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    // Inicializar Hibernate al arrancar
                    HibernateUtil.getSessionFactory();
                    logger.info("Aplicación iniciada correctamente");
                    
                    // Mostrar formulario
                    FormularioAppORM formulario = new FormularioAppORM();
                    formulario.setVisible(true);
                    
                    // Agregar hook para cerrar recursos al salir
                    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                        logger.info("Cerrando aplicación...");
                        HibernateUtil.shutdown();
                    }));
                    
                } catch (Exception e) {
                    logger.error("Error al iniciar la aplicación", e);
                    JOptionPane.showMessageDialog(null, 
                        "Error al conectar con la base de datos.\n" +
                        "Verifique que:\n" +
                        "1. Oracle está corriendo en 192.168.86.1:1521\n" +
                        "2. Las credenciales son correctas (admin/Fernando)\n" +
                        "3. La base de datos ORMtarea existe\n" +
                        "4. Las tablas fueron creadas con el script SQL\n\n" +
                        "Error: " + e.getMessage(), 
                        "Error de Conexión", 
                        JOptionPane.ERROR_MESSAGE);
                    System.exit(1);
                }
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton Salir;
    private javax.swing.JTable Tabla_usuario;
    private javax.swing.JButton borrar_boton;
    private javax.swing.JTextField contrasena_input;
    private javax.swing.JTextField correo_input;
    private javax.swing.JComboBox<String> generoo_combo;
    private javax.swing.JButton insertar_boton;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField nombre_input;
    private javax.swing.JTextField usuario_input;
    // End of variables declaration//GEN-END:variables
}
