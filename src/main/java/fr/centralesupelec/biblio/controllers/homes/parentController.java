package fr.centralesupelec.biblio.controllers.homes;

import fr.centralesupelec.biblio.LibraryApplication;
import fr.centralesupelec.biblio.utils.Logs;
import fr.centralesupelec.biblio.utils.Popup;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;

import java.io.IOException;

public abstract class parentController {

    @FXML
    protected void initialize(){
        ObservableList<TabContract> tabs = this.getTabSelector();
        if(tabs == null) return;

        tabs.clear();
        if(this.getTabValues() != null)
            tabs.addAll(this.getTabValues());
    }

    protected void onTabSelection(TabContract selectedTab){

        if(selectedTab == null || selectedTab.getViewPath() == null) return;

        /* TODO
         *  for now, we just create a new tab every time one is requested.
         *  In the future, we might want to check the opened tab, check if one of the same kind exists
         *  And just switch to it, if selectTab.canBeOpenedMultipleTimes() is false.
         */

        FXMLLoader fxmlLoader = new FXMLLoader(LibraryApplication.class.getResource(selectedTab.getViewPath()));

        if(selectedTab.getControllerClass() != null) {
            try {
                fxmlLoader.setController(
                        selectedTab.getControllerClass()
                                .getDeclaredConstructor(parentController.class)
                                .newInstance(this)
                );
            } catch (ReflectiveOperationException e) {
                Logs.error(e);
                Popup.error(e.getMessage());
                return;
            }
        }

        Node newTabContent;
        try {
            newTabContent = fxmlLoader.load();
        } catch (IOException e) {
            Popup.error("Failed to load FXML: " + e.getMessage());
            Logs.error(e);
            return;
        }

        this.addNewTab(selectedTab, newTabContent);
    }

    /*
     * It would be better to create an interface with this method, and then create another
     * Abstract class that inherits this one, and implements the following method.
     * But tbh it seems a bit overcomplicated for this app.
     */
    public void addSimpleTab(String title, boolean canBeOpenedMultipleTimes, Node content){
        this.addNewTab(
                new TabContract() {
                    @Override
                    public String getViewPath() {
                        // Not needed, it has already been loaded (thus the content parameter).
                        return null;
                    }

                    @Override
                    public String getVisibleName() {
                        return title;
                    }

                    @Override
                    public Class<?> getControllerClass() {
                        // Same as viewPath
                        return null;
                    }

                    @Override
                    public boolean canBeOpenedMultipleTimes() {
                        return canBeOpenedMultipleTimes;
                    }
                },
                content
        );
    }

    protected abstract ObservableList<TabContract> getTabSelector();
    protected abstract TabContract[] getTabValues();
    protected abstract void addNewTab(TabContract tab, Node content);
}
