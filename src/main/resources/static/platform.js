const workspace = document.querySelector('#workspace');
const courseList = document.querySelector('#courses');
const studentSelect = document.querySelector('#student');
const status = document.querySelector('#status');
const dateFormat = new Intl.DateTimeFormat('ru', { dateStyle: 'medium', timeStyle: 'short' });
let currentCourse = null;
let requestNumber = 0;
let messageTimer;

function el(tag, value, className) {
  const node = document.createElement(tag);
  if (value) node.textContent = value;
  if (className) node.className = className;
  return node;
}

async function api(path, method = 'GET', body, allowMissing = false) {
  const options = { method };
  if (body !== undefined) {
    options.headers = { 'Content-Type': 'application/json' };
    options.body = JSON.stringify(body);
  }
  const response = await fetch('/api' + path, options);
  if (allowMissing && response.status === 404) return null;
  if (response.status === 204) return null;
  const data = await response.json();
  if (!response.ok) throw new Error(data.detail ?? 'Не удалось выполнить запрос.');
  return data;
}

function notify(message) {
  clearTimeout(messageTimer);
  status.textContent = message;
  status.hidden = false;
  messageTimer = setTimeout(() => { status.hidden = true; }, 5000);
}

async function run(button, action) {
  button.disabled = true;
  try {
    await action();
  } catch (error) {
    notify(error.message);
  } finally {
    button.disabled = false;
  }
}

function assignmentPanel(assignment, submission, studentId, enrollment) {
  const panel = el('article', null, 'panel');
  panel.append(el('h3', assignment.title), el('p', assignment.description));
  const deadline = assignment.dueAt ? ' · Срок сдачи ' + dateFormat.format(new Date(assignment.dueAt)) : '';
  panel.append(el('p', 'Максимальный балл ' + assignment.maxScore + deadline, 'meta'));
  if (submission) {
    const grade = submission.score === null ? 'Работа на проверке' : 'Оценка ' + submission.score + ' из ' + assignment.maxScore;
    panel.append(el('p', grade, 'result'));
    if (submission.feedback) panel.append(el('p', submission.feedback));
  } else if (enrollment) {
    const form = el('form');
    const label = el('label', 'Ваше решение');
    const answer = el('textarea');
    answer.name = 'content';
    answer.maxLength = 8000;
    answer.required = true;
    const submit = el('button', 'Отправить решение');
    label.append(answer);
    form.append(label, submit);
    form.addEventListener('submit', event => {
      event.preventDefault();
      run(submit, async () => {
        await api('/assignments/' + assignment.id + '/submissions', 'POST', { studentId, content: answer.value });
        notify('Решение принято.');
        if (studentId === Number(studentSelect.value)) await openCourse(currentCourse);
      });
    });
    panel.append(form);
  }
  return panel;
}

function quizPanel(quiz, studentId, enrollment, attempts) {
  const panel = el('article', null, 'panel');
  panel.append(el('h3', quiz.title));
  const latest = attempts.filter(attempt => attempt.quizId === quiz.id).at(-1);
  const result = el('p', latest ? 'Последний результат: ' + latest.score + ' из ' + latest.maxScore : '', 'result');
  result.setAttribute('role', 'status');
  if (enrollment) {
    const form = el('form');
    for (const question of quiz.questions) {
      const field = el('fieldset');
      field.append(el('legend', question.text));
      for (const option of question.options) {
        const label = el('label', null, 'choice');
        const input = el('input');
        input.type = question.type === 'SINGLE_CHOICE' ? 'radio' : 'checkbox';
        input.name = String(question.id);
        input.value = String(option.id);
        label.append(input, ' ' + option.text);
        field.append(label);
      }
      form.append(field);
    }
    const submit = el('button', 'Завершить тест');
    form.append(submit);
    form.addEventListener('submit', event => {
      event.preventDefault();
      const data = new FormData(form);
      const answers = Object.fromEntries(quiz.questions.map(question =>
        [question.id, data.getAll(String(question.id)).map(Number)]));
      run(submit, async () => {
        const attempt = await api('/quizzes/' + quiz.id + '/attempts', 'POST', { studentId, answers });
        result.textContent = 'Последний результат: ' + attempt.score + ' из ' + attempt.maxScore;
      });
    });
    panel.append(form);
  }
  panel.append(result);
  return panel;
}

async function renderModule(item, studentId, enrollment, submissions, attempts, expanded) {
  const block = el('details');
  block.open = expanded;
  block.append(el('summary', item.module.title));
  const quizRequest = api('/modules/' + item.module.id + '/quiz', 'GET', undefined, true);
  const lessons = await Promise.all(item.lessons.map(async lesson => {
    const [materials, assignments] = await Promise.all([
      api('/lessons/' + lesson.id + '/materials'), api('/lessons/' + lesson.id + '/assignments')
    ]);
    const section = el('section', null, 'lesson');
    section.append(el('h3', lesson.title), el('p', lesson.content));
    for (const material of materials) {
      const link = el('a', material.title);
      const url = new URL(material.url);
      if (url.protocol === 'https:' || url.protocol === 'http:') {
        link.href = url.href;
        const paragraph = el('p');
        paragraph.append(link);
        section.append(paragraph);
      }
    }
    for (const assignment of assignments) {
      section.append(assignmentPanel(assignment, submissions.find(s => s.assignmentId === assignment.id), studentId, enrollment));
    }
    return section;
  }));
  const quiz = await quizRequest;
  block.append(...lessons);
  if (quiz) block.append(quizPanel(quiz, studentId, enrollment, attempts));
  return block;
}

async function openCourse(id) {
  currentCourse = id;
  const request = ++requestNumber;
  const studentId = Number(studentSelect.value);
  for (const button of courseList.children) {
    button.setAttribute('aria-current', String(Number(button.dataset.id) === id));
  }
  workspace.setAttribute('aria-busy', 'true');
  try {
    const [details, sessions, enrollment, submissions, attempts] = await Promise.all([
      api('/courses/' + id), api('/courses/' + id + '/sessions'),
      studentId ? api('/courses/' + id + '/enrollments/' + studentId, 'GET', undefined, true) : null,
      studentId ? api('/users/' + studentId + '/submissions') : [],
      studentId ? api('/users/' + studentId + '/quiz-attempts') : []
    ]);
    const hero = el('header', null, 'panel hero');
    hero.append(el('h1', details.course.title), el('p', details.course.description));
    if (details.course.tags.length > 0) hero.append(el('p', details.course.tags.map(tag => tag.name).join(' · '), 'meta'));
    if (studentId) {
      const button = el('button', enrollment ? 'Отписаться' : 'Записаться на курс');
      button.addEventListener('click', () => run(button, async () => {
        if (enrollment) await api('/courses/' + id + '/enrollments/' + studentId, 'DELETE');
        else await api('/courses/' + id + '/enrollments', 'POST', { studentId });
        if (id === currentCourse) await openCourse(id);
      }));
      hero.append(button);
    }
    const modules = await Promise.all(details.modules.map((mod, index) =>
      renderModule(mod, studentId, enrollment, submissions, attempts, index === 0)));
    if (request !== requestNumber) return;
    workspace.replaceChildren(hero, el('h2', 'Программа курса'), ...modules);
    if (!modules.length) workspace.append(el('p', 'В этом курсе пока нет модулей.', 'meta'));
    if (sessions.length) {
      const schedule = el('section', null, 'panel');
      schedule.append(el('h3', 'Расписание занятий'));
      for (const session of sessions) {
        const date = dateFormat.format(new Date(session.startsAt));
        schedule.append(el('p', date + ' · ' + session.title));
      }
      workspace.append(schedule);
    }
  } catch (error) {
    if (request === requestNumber) workspace.replaceChildren(el('p', error.message));
  } finally {
    if (request === requestNumber) workspace.setAttribute('aria-busy', 'false');
  }
}

try {
  const [courses, users] = await Promise.all([api('/courses'), api('/users')]);
  const students = users.filter(user => user.role === 'STUDENT');
  for (const student of students) {
    const option = el('option', student.name);
    option.value = String(student.id);
    studentSelect.append(option);
  }
  if (!students.length) {
    studentSelect.append(el('option', 'Студентов пока нет'));
    studentSelect.value = '';
    studentSelect.disabled = true;
  }
  for (const course of courses) {
    const button = el('button', course.title);
    button.dataset.id = course.id;
    button.addEventListener('click', () => openCourse(course.id));
    courseList.append(button);
  }
  studentSelect.addEventListener('change', () => {
    if (currentCourse !== null) openCourse(currentCourse);
  });
  if (courses.length) await openCourse(courses[0].id);
  else workspace.replaceChildren(el('h1', 'Курсов пока нет'), el('p', 'Создайте первый курс через REST API.'));
} catch (error) {
  workspace.replaceChildren(el('p', error.message));
} finally {
  workspace.setAttribute('aria-busy', 'false');
}
