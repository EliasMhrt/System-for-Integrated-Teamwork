import java.util.ArrayList;

public class SITController {

    private SystemManager manager;

    public SITController(SystemManager manager) {
        this.manager = manager;
    }

    public SystemManager getManager() {
        return this.manager;
    }

    public static boolean isValidDate(String text) {
        return Main.isValidDate(text);
    }

    public boolean canManage(Student user) {
        boolean allowed = false;
        if (user != null) {
            allowed = user.canManage();
        }
        return allowed;
    }

    public boolean canAssign(Student user) {
        boolean allowed = false;
        if (user != null) {
            allowed = user.canAssign();
        }
        return allowed;
    }

    public ArrayList<Student> getStudents() {
        return this.manager.getStudents();
    }

    public ArrayList<Project> getProjects() {
        return this.manager.getProjects();
    }

    public Student addStudent(String id, String name, String number, String email,
                              String role, Student actor) {
        if (this.canManage(actor) == false || id == null || name == null
                || number == null || email == null) {
            return null;
        }
        if (this.manager.findStudentById(id) != null
                || this.manager.findStudentByNumber(number) != null) {
            return null;
        }
        Student added = this.manager.addStudent(id, name, number, email, role);
        this.manager.saveToFile();
        return added;
    }

    public Project addProject(String name, String description, String deadline, Student actor) {
        if (this.canManage(actor) == false || name == null || name.trim().length() == 0
                || isValidDate(deadline) == false) {
            return null;
        }
        Project project = this.manager.addProject(name, description, deadline);
        project.setCreatorId(actor.getId());
        project.addTeamMember(actor);
        project.addLog(actor.getName(), "Project created by " + actor.getName() + ".");
        this.manager.saveToFile();
        return project;
    }

    public boolean setProjectVisibility(int projectId, boolean visible, Student actor) {
        Project project = this.manager.findProjectById(projectId);
        if (project == null || project.canChangeVisibility(actor) == false) {
            return false;
        }
        if (project.isVisibleToNonMembers() != visible) {
            project.setVisibleToNonMembers(visible);
            String message = visible
                    ? "Project was made visible to non-team members."
                    : "Project was hidden from non-team members.";
            project.addLog(actor.getName(), message);
            this.manager.saveToFile();
        }
        return true;
    }

    public boolean addMember(int projectId, String studentId, Student actor) {
        if (this.canManage(actor) == false) {
            return false;
        }
        boolean added = this.manager.addStudentToProject(projectId, studentId);
        if (added) {
            Project project = this.manager.findProjectById(projectId);
            Student member = this.manager.findStudentById(studentId);
            project.addLog(actor.getName(), member.getName() + " joined the team.");
            this.manager.saveToFile();
        }
        return added;
    }

    public Task addTask(int projectId, String title, String description, String deadline,
                        String assignedStudentId, Student actor) {
        if (this.canAssign(actor) == false || title == null || title.trim().length() == 0
                || isValidDate(deadline) == false || assignedStudentId == null) {
            return null;
        }
        Task task = this.manager.addTaskToProject(projectId, title, description,
                deadline, assignedStudentId);
        if (task != null) {
            Project project = this.manager.findProjectById(projectId);
            String assignedName = "nobody";
            Student assigned = this.manager.findStudentById(assignedStudentId);
            if (assigned != null) {
                assignedName = assigned.getName();
            }
            project.addLog(actor.getName(), "Task '" + title + "' was assigned to "
                    + assignedName + ".");
            this.manager.saveToFile();
        }
        return task;
    }

    public boolean updateTask(int projectId, int taskId, String title, String description,
                              String deadline, String assignedStudentId, Student actor) {
        if (this.canManage(actor) == false) {
            return false;
        }
        Project project = this.manager.findProjectById(projectId);
        Task task = null;
        if (project != null) {
            task = project.findTaskById(taskId);
        }
        if (task == null) {
            return false;
        }
        String oldTitle = task.getTitle();
        boolean updated = this.manager.updateTask(projectId, taskId, title, description,
                deadline, assignedStudentId);
        if (updated) {
            project.addLog(actor.getName(), "Task '" + oldTitle + "' was edited.");
            this.manager.saveToFile();
        }
        return updated;
    }

    public boolean deleteTask(int projectId, int taskId, Student actor) {
        if (this.canManage(actor) == false) {
            return false;
        }
        boolean deleted = this.manager.deleteTask(projectId, taskId);
        if (deleted) {
            this.manager.saveToFile();
        }
        return deleted;
    }

    public boolean setTaskStatus(int projectId, int taskId, String status, Student actor) {
        Project project = this.manager.findProjectById(projectId);
        if (project == null) {
            return false;
        }
        Task task = project.findTaskById(taskId);
        if (task == null || status == null) {
            return false;
        }
        boolean allowed = this.canManage(actor)
                || task.getAssignedStudentId().equals(actor.getId());
        if (allowed == false) {
            return false;
        }
        String oldStatus = task.getStatus();
        task.setStatus(status);
        if (oldStatus.equals(task.getStatus()) == false) {
            project.addLog(actor.getName(), "Task '" + task.getTitle()
                    + "' changed from " + oldStatus + " to " + task.getStatus() + ".");
            this.manager.saveToFile();
        }
        return true;
    }

    public boolean removeStudentFromProject(int projectId, String studentId, Student actor) {
        if (this.canManage(actor) == false) {
            return false;
        }
        boolean removed = this.manager.removeStudentFromProject(projectId, studentId);
        if (removed) {
            this.manager.saveToFile();
        }
        return removed;
    }

    public boolean deleteStudent(String studentId, Student actor) {
        if (this.canManage(actor) == false) {
            return false;
        }
        boolean deleted = this.manager.deleteStudent(studentId);
        if (deleted) {
            this.manager.saveToFile();
        }
        return deleted;
    }

    public boolean addMilestone(int projectId, String title, String date,
                                String kind, Student actor) {
        if (this.canManage(actor) == false || title == null
                || title.trim().length() == 0 || isValidDate(date) == false) {
            return false;
        }
        boolean added = this.manager.addMilestone(projectId, title, date, kind);
        if (added) {
            Project project = this.manager.findProjectById(projectId);
            project.addLog(actor.getName(), kind + " '" + title + "' was added for " + date + ".");
            this.manager.saveToFile();
        }
        return added;
    }

    public boolean addLog(int projectId, String message, Student actor) {
        Project project = this.manager.findProjectById(projectId);
        if (project == null || actor == null || message == null || message.trim().length() == 0
                || project.isStudentOnTeam(actor.getId()) == false) {
            return false;
        }
        boolean added = this.manager.addLog(projectId, actor.getName(), message.trim());
        if (added) {
            this.manager.saveToFile();
        }
        return added;
    }

    public boolean save() {
        return this.manager.saveToFile();
    }

    public int getStudentCount() {
        return this.manager.getStudents().size();
    }

    public int getProjectCount() {
        return this.manager.getProjects().size();
    }

    public boolean canViewNotifications(Student user) {
        return user != null && user.getNotifyEnabled();
    }

    public String getSystemSummary(Student actor) {
        if (actor == null) {
            return "No signed-in user";
        }
        return actor.getName() + " | Students: " + this.getStudentCount()
                + " | Projects: " + this.getProjectCount();
    }
}
