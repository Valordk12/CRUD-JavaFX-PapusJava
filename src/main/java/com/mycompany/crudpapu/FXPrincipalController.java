/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.crudpapu;

import java.io.File;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.FileChooser;

/**
 * FXML Controller class
 *
 * @author angel
 */
public class FXPrincipalController implements Initializable {

    @FXML

    private ComboBox<String> cbsexo = new ComboBox<>();
    private File selectedFile;

    @FXML
    private TextField txtnombreimagen;

    @FXML
    private ImageView vistaimagen;

    @FXML
    private TextField txtnombre;

    @FXML
    private TextField txtapellidos;

    @FXML
    private TableView<Object[]> tbUsuarios;

    @FXML
    private TextField txtid;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        /*Clases.Conexion objetoConexion = new Clases.Conexion();
        objetoConexion.estableceConexion(); */

        Clases.Usuarios objetoUsuarios = new Clases.Usuarios();
        objetoUsuarios.mostrarSexoCombo(cbsexo);
        objetoUsuarios.MostrarUsuarios(tbUsuarios);
        
        txtid.setDisable(true);
        txtnombreimagen.setDisable(true);
    }

    @FXML
    private void openFileChooser(ActionEvent event) {

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar Imagen");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.gif")
        );

        selectedFile = fileChooser.showOpenDialog(null);

        if (selectedFile != null) {

            txtnombreimagen.setText("Imagen Seleccionada: " + selectedFile.getName());

            try {
                Image image = new Image(selectedFile.toURI().toString());
                vistaimagen.setImage(image);
            } catch (Exception e) {
                txtnombreimagen.setText("Error al cargar imagen");
            }
        } else {
            txtnombreimagen.setText("Error de seleccion");
        }

    }

    @FXML

    private void guardarUsuario(ActionEvent event) {

        Clases.Usuarios objetoUsuarios = new Clases.Usuarios();
        objetoUsuarios.AgregarUsuario(txtnombre, txtapellidos, cbsexo, selectedFile);
        tbUsuarios.getColumns().clear();
        tbUsuarios.getItems().clear();
        objetoUsuarios.MostrarUsuarios(tbUsuarios);
        objetoUsuarios.limpiarCampos(txtid, txtnombre, txtapellidos, cbsexo);
    }

    @FXML

    private void seleccionarUsuario(MouseEvent event) {
        Clases.Usuarios objetoUsuarios = new Clases.Usuarios();
        objetoUsuarios.seleccionarUsuario(tbUsuarios, txtid, txtnombre, txtapellidos, cbsexo, vistaimagen, selectedFile);
    }

    @FXML

    private void modificarUsuario(ActionEvent event) {
        Clases.Usuarios objetoUsuarios = new Clases.Usuarios();
        objetoUsuarios.modificarUsuario(txtid, txtnombre, txtapellidos, cbsexo, selectedFile);
        tbUsuarios.getColumns().clear();
        tbUsuarios.getItems().clear();
        objetoUsuarios.MostrarUsuarios(tbUsuarios);
        objetoUsuarios.limpiarCampos(txtid, txtnombre, txtapellidos, cbsexo);
    }

    @FXML

    private void eliminarUsuario(ActionEvent event) {

        Clases.Usuarios objetoUsuarios = new Clases.Usuarios();
        objetoUsuarios.eliminarUsuario(txtid);
        tbUsuarios.getColumns().clear();
        tbUsuarios.getItems().clear();
        objetoUsuarios.MostrarUsuarios(tbUsuarios);
        objetoUsuarios.limpiarCampos(txtid, txtnombre, txtapellidos, cbsexo);
    }

}
