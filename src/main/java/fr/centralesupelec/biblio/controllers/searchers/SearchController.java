package fr.centralesupelec.biblio.controllers.searchers;

import fr.centralesupelec.biblio.LibraryApplication;
import fr.centralesupelec.biblio.utils.Logs;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.util.List;

public abstract class SearchController<T> {

    protected final String fxmlResourcePath;

    // TODO default values?
    protected final List<T> defaultValues;

    public SearchController(String fxmlResourcePath) {
        this(fxmlResourcePath,null);
    }

    public SearchController(String fxmlResourcePath, List<T> defaultValues) {
        this.fxmlResourcePath = fxmlResourcePath;
        this.defaultValues = defaultValues;
    }

    @FXML
    protected void initialize() {
        if(defaultValues != null)
            load(defaultValues);

        TextField field = this.getSearchTextField();
        if(field == null) return;

        field.textProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if(newValue == null || newValue.isEmpty()){
                        if(defaultValues != null)
                            load(defaultValues);
                        return;
                    }

                    List<T> toLoad = search(newValue);
                    if(toLoad != null)
                        load(toLoad);
                }
        );
    }

    protected Node getNodeFromObject(T object){
        FXMLLoader loader =  new FXMLLoader(LibraryApplication.class.getResource(fxmlResourcePath));

        Object controller = this.getController(object);
        if(controller != null)
            loader.setController(this.getController(object));

        try {
            return loader.load();
        } catch (IOException e) {
            Logs.error(e);
            return null;
        }
    }

    protected void load(List<T> toLoad){
        ObservableList<Node> nodes = this.getObservableList();
        if(nodes == null) return;

        nodes.clear();
        nodes.addAll(
                toLoad
                        .stream()
                        .map(this::getNodeFromObject)
                        .toList()
        );
    }

    protected abstract List<T> search(String searchTerm);
    protected abstract ObservableList<Node> getObservableList();
    protected abstract Object getController(T o);
    protected abstract TextField getSearchTextField();
}
