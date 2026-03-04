package dev.chris.howtheheck.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import dev.chris.howtheheck.HowTheHeck;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ProjectManager {
    private static final ProjectManager INSTANCE = new ProjectManager();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type PROJECT_LIST_TYPE = new TypeToken<List<Project>>() {}.getType();

    private final List<Project> projects = new ArrayList<>();
    private Path savePath;

    private ProjectManager() {}

    public static ProjectManager getInstance() {
        return INSTANCE;
    }

    /**
     * Set save path based on current server/world.
     * Call this when joining a world.
     */
    public void setSavePath(String worldName) {
        savePath = Minecraft.getInstance().gameDirectory.toPath()
                .resolve("howtheheck")
                .resolve(worldName)
                .resolve("projects.json");
        load();
    }

    /**
     * Use a default save path if no world name is available.
     */
    public void ensureSavePath() {
        if (savePath == null) {
            savePath = Minecraft.getInstance().gameDirectory.toPath()
                    .resolve("howtheheck")
                    .resolve("default")
                    .resolve("projects.json");
            load();
        }
    }

    public List<Project> getProjects() {
        ensureSavePath();
        return Collections.unmodifiableList(projects);
    }

    public Project addProject(String name, String description) {
        ensureSavePath();
        Project project = new Project(name, description);
        projects.add(project);
        save();
        return project;
    }

    public void removeProject(String projectId) {
        projects.removeIf(p -> p.getId().equals(projectId));
        save();
    }

    public Project getProject(String projectId) {
        return projects.stream()
                .filter(p -> p.getId().equals(projectId))
                .findFirst()
                .orElse(null);
    }

    public void addTodo(String projectId, String text) {
        Project project = getProject(projectId);
        if (project != null) {
            project.addTodo(text);
            save();
        }
    }

    public void toggleTodo(String projectId, String todoId) {
        Project project = getProject(projectId);
        if (project != null) {
            TodoItem todo = project.findTodo(todoId);
            if (todo != null) {
                todo.toggle();
                save();
            }
        }
    }

    public void removeTodo(String projectId, String todoId) {
        Project project = getProject(projectId);
        if (project != null) {
            project.removeTodo(todoId);
            save();
        }
    }

    private void save() {
        if (savePath == null) return;
        try {
            Files.createDirectories(savePath.getParent());
            Files.writeString(savePath, GSON.toJson(projects));
        } catch (IOException e) {
            HowTheHeck.LOGGER.error("Failed to save projects", e);
        }
    }

    private void load() {
        projects.clear();
        if (savePath != null && Files.exists(savePath)) {
            try {
                String json = Files.readString(savePath);
                List<Project> loaded = GSON.fromJson(json, PROJECT_LIST_TYPE);
                if (loaded != null) {
                    projects.addAll(loaded);
                }
            } catch (Exception e) {
                HowTheHeck.LOGGER.error("Failed to load projects", e);
            }
        }
    }
}
