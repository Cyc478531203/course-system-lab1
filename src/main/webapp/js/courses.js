'use strict';

const message = document.querySelector('#message');
const list = document.querySelector('#course-list');
const emptyMessage = document.querySelector('#empty-message');
const refreshButton = document.querySelector('#refresh-button');
const fields = ['courseId', 'courseName', 'teacherName', 'credits', 'capacity', 'remaining'];

async function loadCourses() {
    refreshButton.disabled = true;
    message.textContent = '正在查询…';
    list.replaceChildren();
    emptyMessage.hidden = true;
    try {
        const response = await fetch('./api/courses', {credentials: 'same-origin'});
        const result = await response.json();
        if (response.status === 401 && result.code === 'UNAUTHORIZED') {
            message.textContent = '请先登录。';
            location.replace('./index.html?reason=unauthorized');
            return;
        }
        if (response.status === 500 && result.code === 'INTERNAL_ERROR') {
            message.textContent = '服务器内部错误，请稍后重试。';
            return;
        }
        if (response.status !== 200 || result.code !== 'SUCCESS' || !Array.isArray(result.data)) {
            message.textContent = '课程响应异常，请稍后重试。';
            return;
        }
        for (const course of result.data) {
            const row = document.createElement('tr');
            for (const field of fields) {
                const cell = document.createElement('td');
                cell.textContent = course[field];
                row.append(cell);
            }
            list.append(row);
        }
        emptyMessage.hidden = result.data.length !== 0;
        message.textContent = '';
    } catch (error) {
        message.textContent = '请求失败，请检查网络或服务器后重试。';
    } finally {
        refreshButton.disabled = false;
    }
}

refreshButton.addEventListener('click', loadCourses);
loadCourses();
