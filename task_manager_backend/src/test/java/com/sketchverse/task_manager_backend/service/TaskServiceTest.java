package com.sketchverse.task_manager_backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import com.sketchverse.task_manager_backend.dto.TaskRequestDTO;
import com.sketchverse.task_manager_backend.dto.TaskResponseDTO;
import com.sketchverse.task_manager_backend.event.TaskCreatedEvent;
import com.sketchverse.task_manager_backend.exception.InvalidTaskInputException;
import com.sketchverse.task_manager_backend.exception.TaskNotFoundException;
import com.sketchverse.task_manager_backend.exception.UserNotFoundException;
import com.sketchverse.task_manager_backend.mapper.TaskMapper;
import com.sketchverse.task_manager_backend.model.Task;
import com.sketchverse.task_manager_backend.model.TaskStatus;
import com.sketchverse.task_manager_backend.model.User;
import com.sketchverse.task_manager_backend.repository.TaskRepo;
import com.sketchverse.task_manager_backend.repository.UserRepo;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepo repo;

    @Mock
    private UserRepo userRepo;

    @Mock
    private TaskMapper taskMapper;

    //addTask publishes a TaskCreatedEvent; a mock lets us check it without running the real async listener
    @Mock
    private ApplicationEventPublisher publisher;

    @InjectMocks
    private TaskService taskService;

    @Test
    void getAllTasksReturnsEmptyListWhenNoTasksExist() {
        when(repo.findAll()).thenReturn(List.of());

        assertEquals(List.of(), taskService.getAllTasks());

        verify(repo).findAll();
        verifyNoInteractions(taskMapper);
    }

    @Test
    void getAllTasksMapsEveryTask() {
        Task firstTask = task(1L);
        Task secondTask = task(2L);
        TaskResponseDTO firstResponse = response(1L);
        TaskResponseDTO secondResponse = response(2L);
        when(repo.findAll()).thenReturn(List.of(firstTask, secondTask));
        when(taskMapper.mapTaskToTaskResponse(firstTask)).thenReturn(firstResponse);
        when(taskMapper.mapTaskToTaskResponse(secondTask)).thenReturn(secondResponse);

        assertEquals(List.of(firstResponse, secondResponse), taskService.getAllTasks());

        verify(taskMapper).mapTaskToTaskResponse(firstTask);
        verify(taskMapper).mapTaskToTaskResponse(secondTask);
    }

    @Test
    void getTaskByIdMapsTaskWhenFound() {
        Task task = task(1L);
        task.setUser(user(7L));
        TaskResponseDTO expectedResponse = response(1L);
        when(repo.findById(1L)).thenReturn(Optional.of(task));
        when(taskMapper.mapTaskToTaskResponse(task)).thenReturn(expectedResponse);

        assertSame(expectedResponse, taskService.getTaskById(1L, 7L));
    }

    @Test
    void getTaskByIdThrowsWhenTaskDoesNotExist() {
        when(repo.findById(42L)).thenReturn(Optional.empty());

        TaskNotFoundException exception = assertThrows(
                TaskNotFoundException.class,
                () -> taskService.getTaskById(42L, 7L));

        assertEquals("Task not found with id: 42", exception.getMessage());
        verifyNoInteractions(taskMapper);
    }

    @Test
    void getTaskByIdThrowsNotFoundWhenTaskBelongsToAnotherUser() {
        Task task = task(1L);
        task.setUser(user(7L));
        when(repo.findById(1L)).thenReturn(Optional.of(task));

        TaskNotFoundException exception = assertThrows(
                TaskNotFoundException.class,
                () -> taskService.getTaskById(1L, 8L));

        assertEquals("Task not found with id: 1", exception.getMessage());
        verifyNoInteractions(taskMapper);
    }

    @Test
    void getTasksByUserIdReturnsEmptyListWhenUserHasNoTasks() {
        User user = user(7L);
        user.setTasks(List.of());
        when(userRepo.findById(7L)).thenReturn(Optional.of(user));

        assertEquals(List.of(), taskService.getTasksByUserId(7L));

        verifyNoInteractions(taskMapper);
    }

    @Test
    void getTasksByUserIdMapsEveryTask() {
        Task firstTask = task(1L);
        Task secondTask = task(2L);
        User user = user(7L);
        user.setTasks(List.of(firstTask, secondTask));
        TaskResponseDTO firstResponse = response(1L);
        TaskResponseDTO secondResponse = response(2L);
        when(userRepo.findById(7L)).thenReturn(Optional.of(user));
        when(taskMapper.mapTaskToTaskResponse(firstTask)).thenReturn(firstResponse);
        when(taskMapper.mapTaskToTaskResponse(secondTask)).thenReturn(secondResponse);

        assertEquals(List.of(firstResponse, secondResponse), taskService.getTasksByUserId(7L));

        verify(taskMapper).mapTaskToTaskResponse(firstTask);
        verify(taskMapper).mapTaskToTaskResponse(secondTask);
    }

    @Test
    void getTasksByUserIdThrowsWhenUserDoesNotExist() {
        when(userRepo.findById(7L)).thenReturn(Optional.empty());

        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> taskService.getTasksByUserId(7L));

        assertEquals("User not found", exception.getMessage());
        verifyNoInteractions(taskMapper);
    }

    @Test
    void addTaskAssociatesUserBeforeSavingAndMapsSavedTask() {
        TaskRequestDTO request = request(TaskStatus.IN_PROGRESS);
        User user = user(7L);
        Task mappedTask = task(0L);
        Task savedTask = task(1L);
        TaskResponseDTO expectedResponse = response(1L);
        when(userRepo.findById(7L)).thenReturn(Optional.of(user));
        when(taskMapper.mapTaskRequestToTask(request)).thenReturn(mappedTask);
        when(repo.save(any(Task.class))).thenAnswer(invocation -> {
            Task taskToSave = invocation.getArgument(0);
            assertSame(user, taskToSave.getUser());
            return savedTask;
        });
        when(taskMapper.mapTaskToTaskResponse(savedTask)).thenReturn(expectedResponse);

        assertSame(expectedResponse, taskService.addTask(request, 7L));

        ArgumentCaptor<Task> taskCaptor = ArgumentCaptor.forClass(Task.class);
        verify(repo).save(taskCaptor.capture());
        assertSame(mappedTask, taskCaptor.getValue());
        assertSame(user, taskCaptor.getValue().getUser());
        verify(taskMapper).mapTaskToTaskResponse(savedTask);
        //the "task created" event is published with the saved task's title and the owner's id
        verify(publisher).publishEvent(new TaskCreatedEvent(savedTask.getTitle(), 7L));
    }

    @Test
    void addTaskThrowsAndDoesNotSaveWhenUserDoesNotExist() {
        TaskRequestDTO request = request(TaskStatus.PENDING);
        when(userRepo.findById(7L)).thenReturn(Optional.empty());

        InvalidTaskInputException exception = assertThrows(
                InvalidTaskInputException.class,
                () -> taskService.addTask(request, 7L));

        assertEquals("User not found!", exception.getMessage());
        verify(repo, never()).save(any(Task.class));
        verifyNoInteractions(taskMapper);
        //no task was created, so no notification event must be published
        verifyNoInteractions(publisher);
    }

    @Test
    void addTaskWithNullRequestThrowsNullPointerException() {
        when(userRepo.findById(7L)).thenReturn(Optional.of(user(7L)));

        assertThrows(NullPointerException.class, () -> taskService.addTask(null, 7L));

        verify(repo, never()).save(any(Task.class));
    }

    @Test
    void updateTaskUpdatesAndSavesTaskOwnedByRequestUser() {
        Long taskId = 3L;
        User owner = user(7L);
        Task existingTask = task(taskId);
        existingTask.setUser(owner);
        existingTask.setTitle("Old title");
        TaskRequestDTO request = request(TaskStatus.IN_PROGRESS);
        request.setTitle("Updated title");
        TaskResponseDTO expectedResponse = response(taskId);
        when(repo.findById(taskId)).thenReturn(Optional.of(existingTask));
        doAnswer(invocation -> {
            TaskRequestDTO update = invocation.getArgument(0);
            Task target = invocation.getArgument(1);
            target.setTitle(update.getTitle());
            target.setDescription(update.getDescription());
            target.setStatus(update.getStatus());
            return null;
        }).when(taskMapper).updateTaskFromTaskRequestDTO(request, existingTask);
        when(repo.save(existingTask)).thenReturn(existingTask);
        when(taskMapper.mapTaskToTaskResponse(existingTask)).thenReturn(expectedResponse);

        assertSame(expectedResponse, taskService.updateTask(request, taskId, 7L));
        assertEquals("Updated title", existingTask.getTitle());
        assertEquals(TaskStatus.IN_PROGRESS, existingTask.getStatus());
        verify(repo).save(existingTask);
    }

    @Test
    void updateTaskThrowsWhenTaskDoesNotExist() {
        when(repo.findById(3L)).thenReturn(Optional.empty());

        TaskNotFoundException exception = assertThrows(
                TaskNotFoundException.class,
                () -> taskService.updateTask(request(TaskStatus.PENDING), 3L, 7L));

        assertEquals("Task not found with id: 3", exception.getMessage());
        verify(repo, never()).save(any(Task.class));
        verifyNoInteractions(taskMapper);
    }

    @Test
    void updateTaskThrowsNotFoundAndDoesNotSaveWhenTaskBelongsToAnotherUser() {
        Task existingTask = task(3L);
        existingTask.setUser(user(7L));
        when(repo.findById(3L)).thenReturn(Optional.of(existingTask));

        TaskNotFoundException exception = assertThrows(
                TaskNotFoundException.class,
                () -> taskService.updateTask(request(TaskStatus.COMPLETED), 3L, 8L));

        assertEquals("Task not found with id: 3", exception.getMessage());
        verify(repo, never()).save(any(Task.class));
        verifyNoInteractions(taskMapper);
    }

    @Test
    void updateTaskDefaultsStatusToPendingWhenMapperLeavesItNull() {
        Task existingTask = task(3L);
        existingTask.setUser(user(7L));
        existingTask.setStatus(TaskStatus.COMPLETED);
        TaskRequestDTO request = request(null);
        when(repo.findById(3L)).thenReturn(Optional.of(existingTask));
        doAnswer(invocation -> {
            Task target = invocation.getArgument(1);
            target.setStatus(null);
            return null;
        }).when(taskMapper).updateTaskFromTaskRequestDTO(request, existingTask);
        when(repo.save(existingTask)).thenReturn(existingTask);
        when(taskMapper.mapTaskToTaskResponse(existingTask)).thenReturn(response(3L));

        taskService.updateTask(request, 3L, 7L);

        assertEquals(TaskStatus.PENDING, existingTask.getStatus());
        verify(repo).save(existingTask);
    }

    @Test
    void deleteTaskDeletesTaskAfterFindingIt() {
        Long taskId = 3L;
        Task task = task(taskId);
        task.setUser(user(7L));
        when(repo.findById(taskId)).thenReturn(Optional.of(task));

        taskService.deleteTask(taskId, 7L);

        InOrder inOrder = inOrder(repo);
        inOrder.verify(repo).findById(taskId);
        inOrder.verify(repo).delete(task);
    }

    @Test
    void deleteTaskDoesNotDeleteWhenTaskDoesNotExist() {
        when(repo.findById(3L)).thenReturn(Optional.empty());

        TaskNotFoundException exception = assertThrows(
                TaskNotFoundException.class,
                () -> taskService.deleteTask(3L, 7L));

        assertEquals("Task not found with id: 3", exception.getMessage());
        verify(repo, never()).delete(any(Task.class));
    }

    @Test
    void deleteTaskThrowsNotFoundAndDoesNotDeleteWhenTaskBelongsToAnotherUser() {
        Task task = task(3L);
        task.setUser(user(7L));
        when(repo.findById(3L)).thenReturn(Optional.of(task));

        TaskNotFoundException exception = assertThrows(
                TaskNotFoundException.class,
                () -> taskService.deleteTask(3L, 8L));

        assertEquals("Task not found with id: 3", exception.getMessage());
        verify(repo, never()).delete(any(Task.class));
    }

    private static Task task(Long id) {
        Task task = new Task();
        task.setId(id);
        task.setTitle("Task " + id);
        task.setStatus(TaskStatus.PENDING);
        return task;
    }

    private static User user(Long id) {
        User user = new User();
        user.setUserId(id);
        return user;
    }

    private static TaskRequestDTO request(TaskStatus status) {
        return new TaskRequestDTO("A task", "Description", status);
    }

    private static TaskResponseDTO response(Long id) {
        return new TaskResponseDTO(id, "Task " + id, "Description", TaskStatus.PENDING, null, null, 7L);
    }
}
