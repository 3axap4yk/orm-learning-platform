package ru.ormcourse.platform.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ormcourse.platform.entity.*;
import ru.ormcourse.platform.repository.*;
import ru.ormcourse.platform.web.Requests.*;
import ru.ormcourse.platform.web.Views;
import ru.ormcourse.platform.web.Views.*;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class CatalogService {
    private final AccountRepository accounts;
    private final CategoryRepository categories;
    private final TagRepository tags;
    private final CourseRepository courses;
    private final CourseModuleRepository modules;
    private final LessonRepository lessons;
    private final LessonMaterialRepository materials;
    private final CourseSessionRepository sessions;
    private final ProfileRepository profiles;

    public CatalogService(AccountRepository accounts,
                          CategoryRepository categories,
                          TagRepository tags,
                          CourseRepository courses,
                          CourseModuleRepository modules,
                          LessonRepository lessons,
                          LessonMaterialRepository materials,
                          CourseSessionRepository sessions,
                          ProfileRepository profiles) {
        this.accounts = accounts;
        this.categories = categories;
        this.tags = tags;
        this.courses = courses;
        this.modules = modules;
        this.lessons = lessons;
        this.materials = materials;
        this.sessions = sessions;
        this.profiles = profiles;
    }

    public List<AccountView> listAccounts() {
        return (accounts.findAll(Sort.by("id"))).stream().map(Views::account).toList();
    }

    public AccountView getAccount(long id) {
        return Views.account(Access.require(accounts, id, "Пользователь"));
    }

    @Transactional
    public AccountView createAccount(AccountInput input) {
        Account value = new Account();
        applyAccount(value, input);
        return Views.account(accounts.saveAndFlush(value));
    }

    @Transactional
    public AccountView updateAccount(long id, AccountInput input) {
        Account value = Access.require(accounts, id, "Пользователь");
        applyAccount(value, input);
        return Views.account(value);
    }

    @Transactional
    public void deleteAccount(long id) {
        Account value = Access.require(accounts, id, "Пользователь");
        profiles.findByAccountId(id).ifPresent(profiles::delete);
        accounts.delete(value);
    }

    private void applyAccount(Account value, AccountInput input) {
        if (value.getId() != null && value.getRole() != input.role()) {
            throw PlatformException.invalid("Роль пользователя фиксируется при создании.");
        }
        value.setName(input.name());
        value.setEmail(input.email().strip().toLowerCase(Locale.ROOT));
        value.setRole(input.role());
    }

    public List<NameView> listCategories() {
        return (categories.findAll(Sort.by("id"))).stream().map(Views::category).toList();
    }

    public NameView getCategory(long id) {
        return Views.category(Access.require(categories, id, "Категория"));
    }

    @Transactional
    public NameView createCategory(NameInput input) {
        Category value = new Category();
        applyCategory(value, input);
        return Views.category(categories.saveAndFlush(value));
    }

    @Transactional
    public NameView updateCategory(long id, NameInput input) {
        Category value = Access.require(categories, id, "Категория");
        applyCategory(value, input);
        return Views.category(value);
    }

    @Transactional
    public void deleteCategory(long id) {
        Category value = Access.require(categories, id, "Категория");
        categories.delete(value);
    }

    private void applyCategory(Category value, NameInput input) {
        value.setName(input.name());
    }

    public List<NameView> listTags() {
        return (tags.findAll(Sort.by("id"))).stream().map(Views::tag).toList();
    }

    public NameView getTag(long id) {
        return Views.tag(Access.require(tags, id, "Тег"));
    }

    @Transactional
    public NameView createTag(NameInput input) {
        Tag value = new Tag();
        applyTag(value, input);
        return Views.tag(tags.saveAndFlush(value));
    }

    @Transactional
    public NameView updateTag(long id, NameInput input) {
        Tag value = Access.require(tags, id, "Тег");
        applyTag(value, input);
        return Views.tag(value);
    }

    @Transactional
    public void deleteTag(long id) {
        Tag value = Access.require(tags, id, "Тег");
        tags.delete(value);
    }

    private void applyTag(Tag value, NameInput input) {
        value.setName(input.name());
    }

    public List<CourseView> listCourses(Long categoryId) {
        return (categoryId == null ? courses.findAll(Sort.by("id")) : courses.findByCategoryIdOrderById(categoryId)).stream().map(Views::course).toList();
    }

    public CourseDetails getCourse(long id) {
        return Views.courseDetails(Access.require(courses, id, "Курс"));
    }

    @Transactional
    public CourseView createCourse(CourseInput input) {
        Course value = new Course();
        applyCourse(value, input);
        return Views.course(courses.saveAndFlush(value));
    }

    @Transactional
    public CourseView updateCourse(long id, CourseInput input) {
        Course value = Access.require(courses, id, "Курс");
        applyCourse(value, input);
        return Views.course(value);
    }

    @Transactional
    public void deleteCourse(long id) {
        Course value = Access.require(courses, id, "Курс");
        courses.delete(value);
    }

    private void applyCourse(Course value, CourseInput input) {
        Account teacher = Access.require(accounts, input.teacherId(), "Преподаватель");
        Access.role(teacher, Role.TEACHER);
        value.setTeacher(teacher);
        value.setCategory(Access.require(categories, input.categoryId(), "Категория"));
        Set<Tag> selected = new LinkedHashSet<>();
        if (input.tagIds() != null) {
            for (Long tagId : input.tagIds()) {
                selected.add(Access.require(tags, tagId, "Тег"));
            }
        }
        value.setTags(selected);
        value.setTitle(input.title());
        value.setDescription(input.description());
    }

    public List<ModuleView> listModules(long courseId) {
        return (Access.require(courses, courseId, "Курс").getModules()).stream().map(Views::module).toList();
    }

    public ModuleDetails getModule(long id) {
        return Views.moduleDetails(Access.require(modules, id, "Модуль"));
    }

    @Transactional
    public ModuleView createModule(long courseId, ModuleInput input) {
        CourseModule value = new CourseModule();
        value.setCourse(Access.require(courses, courseId, "Курс"));
        applyModule(value, input);
        return Views.module(modules.saveAndFlush(value));
    }

    @Transactional
    public ModuleView updateModule(long id, ModuleInput input) {
        CourseModule value = Access.require(modules, id, "Модуль");
        applyModule(value, input);
        return Views.module(value);
    }

    @Transactional
    public void deleteModule(long id) {
        CourseModule value = Access.require(modules, id, "Модуль");
        modules.delete(value);
    }

    private void applyModule(CourseModule value, ModuleInput input) {
        value.setTitle(input.title());
        value.setPosition(input.position());
    }

    public List<LessonView> listLessons(long moduleId) {
        return (Access.require(modules, moduleId, "Модуль").getLessons()).stream().map(Views::lesson).toList();
    }

    public LessonView getLesson(long id) {
        return Views.lesson(Access.require(lessons, id, "Урок"));
    }

    @Transactional
    public LessonView createLesson(long moduleId, LessonInput input) {
        Lesson value = new Lesson();
        value.setModule(Access.require(modules, moduleId, "Модуль"));
        applyLesson(value, input);
        return Views.lesson(lessons.saveAndFlush(value));
    }

    @Transactional
    public LessonView updateLesson(long id, LessonInput input) {
        Lesson value = Access.require(lessons, id, "Урок");
        applyLesson(value, input);
        return Views.lesson(value);
    }

    @Transactional
    public void deleteLesson(long id) {
        Lesson value = Access.require(lessons, id, "Урок");
        lessons.delete(value);
    }

    private void applyLesson(Lesson value, LessonInput input) {
        value.setTitle(input.title());
        value.setContent(input.content());
        value.setPosition(input.position());
    }

    public List<MaterialView> listMaterials(long lessonId) {
        Access.require(lessons, lessonId, "Урок");
        return (materials.findByLessonIdOrderById(lessonId)).stream().map(Views::material).toList();
    }

    public MaterialView getMaterial(long id) {
        return Views.material(Access.require(materials, id, "Материал"));
    }

    @Transactional
    public MaterialView createMaterial(long lessonId, MaterialInput input) {
        LessonMaterial value = new LessonMaterial();
        value.setLesson(Access.require(lessons, lessonId, "Урок"));
        applyMaterial(value, input);
        return Views.material(materials.saveAndFlush(value));
    }

    @Transactional
    public MaterialView updateMaterial(long id, MaterialInput input) {
        LessonMaterial value = Access.require(materials, id, "Материал");
        applyMaterial(value, input);
        return Views.material(value);
    }

    @Transactional
    public void deleteMaterial(long id) {
        LessonMaterial value = Access.require(materials, id, "Материал");
        materials.delete(value);
    }

    private void applyMaterial(LessonMaterial value, MaterialInput input) {
        value.setTitle(input.title());
        value.setUrl(input.url());
    }

    public List<SessionView> listSessions(long courseId) {
        Access.require(courses, courseId, "Курс");
        return (sessions.findByCourseIdOrderByStartsAt(courseId)).stream().map(Views::session).toList();
    }

    public SessionView getSession(long id) {
        return Views.session(Access.require(sessions, id, "Занятие"));
    }

    @Transactional
    public SessionView createSession(long courseId, SessionInput input) {
        CourseSession value = new CourseSession();
        value.setCourse(Access.require(courses, courseId, "Курс"));
        applySession(value, input);
        return Views.session(sessions.saveAndFlush(value));
    }

    @Transactional
    public SessionView updateSession(long id, SessionInput input) {
        CourseSession value = Access.require(sessions, id, "Занятие");
        applySession(value, input);
        return Views.session(value);
    }

    @Transactional
    public void deleteSession(long id) {
        CourseSession value = Access.require(sessions, id, "Занятие");
        sessions.delete(value);
    }

    private void applySession(CourseSession value, SessionInput input) {
        if (!input.endsAt().isAfter(input.startsAt())) {
            throw PlatformException.invalid("Время окончания должно быть позже времени начала.");
        }
        value.setTitle(input.title());
        value.setStartsAt(input.startsAt());
        value.setEndsAt(input.endsAt());
    }

    public ProfileView getProfile(long accountId) {
        return Views.profile(profiles.findByAccountId(accountId)
                .orElseThrow(() -> PlatformException.missing("Профиль пользователя", accountId)));
    }

    @Transactional
    public ProfileView saveProfile(long accountId, ProfileInput input) {
        Account account = Access.require(accounts, accountId, "Пользователь");
        Profile value = profiles.findByAccountId(accountId).orElseGet(Profile::new);
        value.setAccount(account);
        value.setBio(input.bio());
        value.setAvatarUrl(input.avatarUrl());
        return Views.profile(profiles.saveAndFlush(value));
    }

    @Transactional
    public void deleteProfile(long accountId) {
        Profile value = profiles.findByAccountId(accountId)
                .orElseThrow(() -> PlatformException.missing("Профиль пользователя", accountId));
        profiles.delete(value);
    }
}
