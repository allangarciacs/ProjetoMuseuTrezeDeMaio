module br.com.museu.projetomuseutrezedemaio {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires jbcrypt;


    opens br.com.museu.projetomuseutrezedemaio to javafx.fxml;
    opens br.com.museu.projetomuseutrezedemaio.controller to javafx.fxml;
    exports br.com.museu.projetomuseutrezedemaio;
    exports br.com.museu.projetomuseutrezedemaio.security;
    opens br.com.museu.projetomuseutrezedemaio.security to javafx.fxml;
}