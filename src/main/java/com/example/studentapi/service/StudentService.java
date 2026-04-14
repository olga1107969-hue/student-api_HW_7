package com.example.studentapi.service;

import com.example.studentapi.model.Student;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentService {
    private final List<Student> students = new ArrayList<>(List.of(
            new Student(1L, "Иван", "Иванов", "ivan@example.com", "Информатика", 1),
            new Student(2L, "Мария", "Петрова", "maria@example.com", "Математика", 2),
            new Student(3L, "Алексей", "Сидоров", "alex@example.com", "Физика", 1),
            new Student(4L, "Анна", "Смирнова", "anna@example.com", "Химия", 2)
    ));

    public List<Student> findAll(String sortBy, int page, int size) {
        List<Student> sortedList = getSortedList(new ArrayList<>(students), sortBy);
        int fromIndex = Math.min(page * size, sortedList.size());
        int toIndex = Math.min(fromIndex + size, sortedList.size());
        return sortedList.subList(fromIndex, toIndex);
    }

    public List<Student> search(String query, String sortBy) {
        List<Student> filtered = students.stream()
                .filter(s -> s.getFirstName().toLowerCase().contains(query.toLowerCase()) ||
                        s.getLastName().toLowerCase().contains(query.toLowerCase()))
                .collect(Collectors.toList());
        return getSortedList(filtered, sortBy);
    }

    private List<Student> getSortedList(List<Student> list, String sortBy) {
        if (sortBy != null) {
            switch (sortBy) {
                case "firstName" -> list.sort(Comparator.comparing(Student::getFirstName));
                case "lastName" -> list.sort(Comparator.comparing(Student::getLastName));
                case "year" -> list.sort(Comparator.comparing(Student::getYear));
            }
        }
        return list;
    }

    public Student findById(Long id) {
        return students.stream()
                .filter(s -> s.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Студент с ID " + id + " не найден"));
    }

    public Student create(Student student) {
        student.setId((long) (students.size() + 1));
        students.add(student);
        return student;
    }

    public Student update(Long id, Student updatedStudent) {
        Student student = findById(id);
        student.setFirstName(updatedStudent.getFirstName());
        student.setLastName(updatedStudent.getLastName());
        student.setEmail(updatedStudent.getEmail());
        student.setCourse(updatedStudent.getCourse());
        student.setYear(updatedStudent.getYear());
        return student;
    }

    public void deleteById(Long id) {
        students.removeIf(s -> s.getId().equals(id));
    }
}