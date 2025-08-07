/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Clases;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.sql.Blob;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Types;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/**
 *
 * @author angel
 */
public class Usuarios {

    public void mostrarSexoCombo(ComboBox<String> comboSexo) {
        Clases.Conexion objetoConexion = new Clases.Conexion();

        comboSexo.getItems().clear();

        comboSexo.setValue("Selecciones el sexo");

        String sql = "select * from sexo;";

        try {
            Statement st = objetoConexion.estableceConexion().createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                int idSexo = rs.getInt("id");

                String nombreSexo = rs.getString("sexo");

                comboSexo.getItems().add(nombreSexo);
                comboSexo.getProperties().put(nombreSexo, idSexo);

            }
        } catch (Exception e) {

            showAlert("ERROR", "Error al mostrarr sexos: " + e.toString());
        } finally {
            objetoConexion.cerrarConexion();
        }
    }

    public void AgregarUsuario(TextField nombre, TextField apellidos, ComboBox<String> combosexo, File foto) {

        Conexion objetoConexion = new Conexion();

        String consulta = "INSERT INTO usuario (nombre,apellidos,fksexo,foto) VALUES (?,?,?,?);";

        try (FileInputStream fis = new FileInputStream(foto); CallableStatement cs = objetoConexion.estableceConexion().prepareCall(consulta)) {

            cs.setString(1, nombre.getText());
            cs.setString(2, apellidos.getText());

            String nombreSexoSeleccionado = combosexo.getSelectionModel().getSelectedItem();

            int idSexo = (int) combosexo.getProperties().get(nombreSexoSeleccionado);

            cs.setInt(3, idSexo);

            cs.setBinaryStream(4, fis, (int) foto.length());

            cs.execute();

            showAlert("Informacion", "Se guardo correctamente");

        } catch (Exception e) {

            showAlert("Informacion", "Error al guardar" + e.toString());
        } finally {

            objetoConexion.cerrarConexion();
        }
    }

    public void MostrarUsuarios(TableView<Object[]> TablaTotalUsuarios) {

        Clases.Conexion objetoConexion = new Clases.Conexion();
        
        TablaTotalUsuarios.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Object[], String> idColumn = new TableColumn<>("Id");
        TableColumn<Object[], String> nombreColumn = new TableColumn<>("Nombres");
        TableColumn<Object[], String> apellidosColumn = new TableColumn<>("Apellidos");
        TableColumn<Object[], String> sexoColumn = new TableColumn<>("Sexo");
        TableColumn<Object[], String> fotoColumn = new TableColumn<>("Foto");

        idColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue()[0].toString()));
        nombreColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue()[1].toString()));
        apellidosColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue()[2].toString()));
        sexoColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue()[3].toString()));
        fotoColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue()[4].toString()));

        TablaTotalUsuarios.getColumns().addAll(idColumn, nombreColumn, apellidosColumn, sexoColumn, fotoColumn);

        String sql = "SELECT usuario.id,usuario.nombre,usuario.apellidos, sexo.sexo, usuario.foto from usuario INNER JOIN sexo ON usuario.fksexo = sexo.id;";

        try {

            Statement st = objetoConexion.estableceConexion().createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                byte[] imageBytes = rs.getBytes("foto");

                Image foto = null;

                if (imageBytes != null) {
                    try {
                        foto = new Image(new ByteArrayInputStream(imageBytes));

                    } catch (Exception e) {

                        showAlert("ERROR", "Eror: " + e.toString());
                    }
                }

                Object[] rowData = {
                    rs.getString("id"),
                    rs.getString("nombre"),
                    rs.getString("apellidos"),
                    rs.getString("sexo"),
                    foto

                };

                TablaTotalUsuarios.getItems().add(rowData);

            }

        } catch (Exception e) {
            showAlert("ERROR", "Error al guardar: " + e.toString());
        } finally {

            objetoConexion.cerrarConexion();
        }

    }

    public void seleccionarUsuario(TableView<Object[]> TablaTotalUsuarios, TextField id, TextField nombre, TextField apellidos, ComboBox<String> combosexo, ImageView vistaImagen, File foto) {

        int fila = TablaTotalUsuarios.getSelectionModel().getSelectedIndex();

        if (fila >= 0) {

            Object[] filaSeleccionada = TablaTotalUsuarios.getItems().get(fila);

            id.setText(filaSeleccionada[0].toString());
            nombre.setText(filaSeleccionada[1].toString());
            apellidos.setText(filaSeleccionada[2].toString());

            combosexo.getSelectionModel().select(filaSeleccionada[3].toString());

            Image imagen = (Image) filaSeleccionada[4];
            vistaImagen.setImage(imagen);

        }

    }

    public void modificarUsuario(TextField id, TextField nombre, TextField apellidos, ComboBox<String> combosexo, File foto) {

        Conexion objetoConexion = new Conexion();

        String consulta = "update usuario SET usuario.nombre = ?, usuario.apellidos = ?,usuario.fksexo = ?,usuario.foto = ? where usuario.id=?";

        try {

            CallableStatement cs = objetoConexion.estableceConexion().prepareCall(consulta);
            cs.setString(1, nombre.getText());
            cs.setString(2, apellidos.getText());

            String nombreSexoSeleccionado = combosexo.getSelectionModel().getSelectedItem();

            int idSexo = (int) combosexo.getProperties().get(nombreSexoSeleccionado);
            cs.setInt(3, idSexo);

            if (foto != null) {

                FileInputStream fis = new FileInputStream(foto);
                cs.setBinaryStream(4, fis, (int) foto.length());
            } else {

                String obtenerImagenActualSQL = "SELECT foto FROM usuario WHERE id = ?";

                try (PreparedStatement obtenerImagen = objetoConexion.estableceConexion().prepareStatement(obtenerImagenActualSQL)) {
                    obtenerImagen.setInt(1, Integer.parseInt(id.getText()));
                    ResultSet rs = obtenerImagen.executeQuery();

                    if (rs.next()) {
                        Blob blob = rs.getBlob("foto");
                        if (blob != null) {
                            cs.setBlob(4, blob);
                        } else {

                            cs.setNull(4, Types.BLOB);
                        }
                    }

                }

            }

            cs.setInt(5, Integer.parseInt(id.getText()));
            cs.execute();

            showAlert("Informacion", "Se modifico");

        } catch (Exception e) {

            showAlert("Informacion", "No se modifico: " + e.toString());

        } finally {

            objetoConexion.cerrarConexion();
        }

    }

    public void eliminarUsuario(TextField id) {

        Conexion objeConexion = new Conexion();

        String consulta = "DELETE FROM usuario WHERE usuario.id =?";

        try {
            CallableStatement cs = objeConexion.estableceConexion().prepareCall(consulta);

            cs.setInt(1, Integer.parseInt(id.getText()));

            cs.execute();

            showAlert("Informacion", "Se elimino correctamente el registro");
        } catch (Exception e) {

            showAlert("ERROR", "No se elimino: " + e.toString());
        } finally {
            objeConexion.cerrarConexion();
        }
    }

    public void limpiarCampos(TextField id, TextField nombre, TextField apellidos, ComboBox<String> combosexo) {

        id.setText("");
        nombre.setText("");
        apellidos.setText("");

    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();

    }
}
