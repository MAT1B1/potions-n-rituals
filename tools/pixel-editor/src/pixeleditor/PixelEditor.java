package pixeleditor;

import com.intellij.openapi.actionSystem.CustomShortcutSet;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.fileEditor.FileDocumentManagerListener;
import com.intellij.openapi.fileEditor.FileEditor;
import com.intellij.openapi.fileEditor.FileEditorState;
import com.intellij.openapi.project.DumbAwareAction;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.util.UserDataHolderBase;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.vfs.VirtualFileManager;
import com.intellij.openapi.vfs.newvfs.BulkFileListener;
import com.intellij.openapi.vfs.newvfs.events.VFileContentChangeEvent;
import com.intellij.openapi.vfs.newvfs.events.VFileEvent;

import javax.imageio.ImageIO;
import javax.swing.JComponent;
import java.awt.image.BufferedImage;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class PixelEditor extends UserDataHolderBase implements FileEditor {
    private static final Logger LOG = Logger.getInstance(PixelEditor.class);
    private static final String SOURCES = "/src/main/resources/", BUILT = "/build/resources/main/";

    private final Project project;
    private final VirtualFile file;
    private final PixelPanel panel;
    private final PropertyChangeSupport listeners = new PropertyChangeSupport(this);
    private boolean modified;
    private boolean readable;

    public PixelEditor(Project project, VirtualFile file) {
        this.project = project;
        this.file = file;
        BufferedImage image;
        try {
            image = read();
        } catch (IOException e) {
            LOG.warn("PNG illisible : " + file.getPath(), e);
            image = null;
        }
        // Un PNG illisible ne doit jamais être écrasé par l'image vide affichée à sa place.
        readable = image != null;
        panel = new PixelPanel(readable ? image : new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB), this::save);
        panel.setOnChange(() -> setModified(true));

        shortcut(panel, "control Z", panel.canvas()::undo);
        shortcut(panel, "control shift Z", panel.canvas()::redo);
        shortcut(panel, "control Y", panel.canvas()::redo);
        // Sur la zone de dessin seulement : dans le champ du code couleur, B et E sont des chiffres.
        shortcut(panel.canvas(), "B", () -> panel.selectTool(PixelCanvas.Tool.PENCIL));
        shortcut(panel.canvas(), "E", () -> panel.selectTool(PixelCanvas.Tool.ERASER));
        shortcut(panel.canvas(), "G", () -> panel.selectTool(PixelCanvas.Tool.FILL));
        shortcut(panel.canvas(), "I", () -> panel.selectTool(PixelCanvas.Tool.PICKER));
        shortcut(panel.canvas(), "S", () -> panel.selectTool(PixelCanvas.Tool.SELECT));
        shortcut(panel.canvas(), "V", () -> panel.selectTool(PixelCanvas.Tool.MOVE));
        shortcut(panel.canvas(), "control A", panel::selectAll);
        shortcut(panel.canvas(), "ESCAPE", panel.canvas()::deselect);
        shortcut(panel.canvas(), "DELETE", panel.canvas()::deleteSelection);
        shortcut(panel.canvas(), "LEFT", () -> panel.canvas().nudge(-1, 0));
        shortcut(panel.canvas(), "RIGHT", () -> panel.canvas().nudge(1, 0));
        shortcut(panel.canvas(), "UP", () -> panel.canvas().nudge(0, -1));
        shortcut(panel.canvas(), "DOWN", () -> panel.canvas().nudge(0, 1));

        var bus = ApplicationManager.getApplication().getMessageBus().connect(this);
        // Ctrl+S et l'enregistrement automatique (en passant à Minecraft, par exemple).
        bus.subscribe(FileDocumentManagerListener.TOPIC, new FileDocumentManagerListener() {
            @Override
            public void beforeAllDocumentsSaving() {
                save();
            }
        });
        bus.subscribe(VirtualFileManager.VFS_CHANGES, new BulkFileListener() {
            @Override
            public void after(List<? extends VFileEvent> events) {
                for (VFileEvent event : events)
                    if (event instanceof VFileContentChangeEvent && file.equals(event.getFile()) && event.getRequestor() != PixelEditor.this)
                        reload();
            }
        });
    }

    private void shortcut(JComponent where, String keys, Runnable action) {
        DumbAwareAction.create(_ -> action.run()).registerCustomShortcutSet(CustomShortcutSet.fromString(keys), where, this);
    }

    private BufferedImage read() throws IOException {
        return ImageIO.read(new ByteArrayInputStream(file.contentsToByteArray()));
    }

    private void reload() {
        // Le dessin en cours l'emporte sur une version extérieure.
        if (modified) return;
        try {
            BufferedImage image = read();
            readable = image != null;
            if (readable) panel.replaceImage(image);
        } catch (IOException e) {
            LOG.warn("Relecture impossible : " + file.getPath(), e);
        }
    }

    public void save() {
        if (!modified || !readable || !file.isValid()) return;
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(panel.canvas().image(), "png", out);
            byte[] bytes = out.toByteArray();
            ApplicationManager.getApplication().<Void, IOException>runWriteAction(() -> {
                file.setBinaryContent(bytes, -1, -1, this);
                return null;
            });
            setModified(false);
            copyToRunningGame(bytes);
        } catch (IOException e) {
            LOG.warn("Enregistrement impossible : " + file.getPath(), e);
            ApplicationManager.getApplication().invokeLater(() ->
                    Messages.showErrorDialog(project, "Impossible d'enregistrer " + file.getName() + " : " + e.getMessage(), "Pixel Editor"));
        }
    }

    /** Le client de dev lit build/resources : y copier la texture permet de la voir avec F3+T, sans relancer. */
    private void copyToRunningGame(byte[] bytes) {
        String path = file.getPath();
        int at = path.lastIndexOf(SOURCES);
        if (at < 0) return;
        Path target = Path.of(path.substring(0, at) + BUILT + path.substring(at + SOURCES.length()));
        try {
            if (Files.isDirectory(target.getParent())) Files.write(target, bytes);
        } catch (IOException e) {
            LOG.info("Copie vers le jeu impossible : " + target, e);
        }
    }

    private void setModified(boolean value) {
        if (modified == value) return;
        modified = value;
        listeners.firePropertyChange(FileEditor.getPropModified(), !value, value);
    }

    public PixelPanel panel() {
        return panel;
    }

    @Override
    public JComponent getComponent() {
        return panel;
    }

    @Override
    public JComponent getPreferredFocusedComponent() {
        return panel.canvas();
    }

    @Override
    public String getName() {
        return "Pixels";
    }

    @Override
    public void setState(FileEditorState state) {}

    @Override
    public boolean isModified() {
        return modified;
    }

    @Override
    public boolean isValid() {
        return file.isValid();
    }

    @Override
    public VirtualFile getFile() {
        return file;
    }

    @Override
    public void deselectNotify() {
        save();
    }

    @Override
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        listeners.addPropertyChangeListener(listener);
    }

    @Override
    public void removePropertyChangeListener(PropertyChangeListener listener) {
        listeners.removePropertyChangeListener(listener);
    }

    @Override
    public void dispose() {}
}
