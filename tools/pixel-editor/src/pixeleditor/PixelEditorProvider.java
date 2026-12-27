package pixeleditor;

import com.intellij.openapi.fileEditor.FileEditor;
import com.intellij.openapi.fileEditor.FileEditorPolicy;
import com.intellij.openapi.fileEditor.FileEditorProvider;
import com.intellij.openapi.project.DumbAware;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;

/** Ajoute l'onglet « Pixels » aux petits PNG ; l'onglet image d'IntelliJ reste à côté. */
public final class PixelEditorProvider implements FileEditorProvider, DumbAware {
    private static final int MAX_WIDTH = 256, MAX_HEIGHT = 2048;
    private static final long PNG_SIGNATURE = 0x89504E470D0A1A0AL;

    @Override
    public boolean accept(Project project, VirtualFile file) {
        if (file.isDirectory() || !file.isInLocalFileSystem() || !"png".equalsIgnoreCase(file.getExtension())) return false;
        // Taille lue dans l'en-tête : les captures d'écran gardent l'affichage normal.
        try (InputStream stream = file.getInputStream(); DataInputStream in = new DataInputStream(stream)) {
            if (in.readLong() != PNG_SIGNATURE) return false;
            in.readLong();
            int width = in.readInt(), height = in.readInt();
            return width > 0 && height > 0 && width <= MAX_WIDTH && height <= MAX_HEIGHT;
        } catch (IOException e) {
            return false;
        }
    }

    @Override
    public boolean acceptRequiresReadAction() {
        return false;
    }

    @Override
    public FileEditor createEditor(Project project, VirtualFile file) {
        return new PixelEditor(project, file);
    }

    @Override
    public String getEditorTypeId() {
        return "matibi-pixel-editor";
    }

    @Override
    public FileEditorPolicy getPolicy() {
        return FileEditorPolicy.PLACE_BEFORE_DEFAULT_EDITOR;
    }
}
