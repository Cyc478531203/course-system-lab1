'use strict';

const form = document.querySelector('#login-form');
const message = document.querySelector('#message');
const button = document.querySelector('#login-button');

if (new URLSearchParams(location.search).get('reason') === 'unauthorized') {
    message.textContent = '请先登录，或重新登录后查看课程。';
}

form.addEventListener('submit', async (event) => {
    event.preventDefault();
    button.disabled = true;
    message.textContent = '正在登录…';
    try {
        const response = await fetch('./api/login', {
            method: 'POST',
            headers: {'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8'},
            body: new URLSearchParams({
                studentId: form.elements.studentId.value,
                password: form.elements.password.value
            }),
            credentials: 'same-origin'
        });
        const result = await response.json();
        // 按 HTTP 状态码和业务 code 判断，不依赖中文提示语判断。
        if (response.status === 200 && result.code === 'SUCCESS') {
            location.assign('./courses.html');
        } else if (response.status === 400 && result.code === 'INVALID_PARAMETER') {
            message.textContent = '请填写有效的学号和密码。';
        } else if (response.status === 401 && result.code === 'INVALID_CREDENTIALS') {
            message.textContent = '学号或密码错误。';
        } else if (response.status === 500 && result.code === 'INTERNAL_ERROR') {
            message.textContent = '服务器内部错误，请稍后重试。';
        } else {
            message.textContent = '登录响应异常，请稍后重试。';
        }
    } catch (error) {
        message.textContent = '请求失败，请检查网络或服务器后重试。';
    } finally {
        form.elements.password.value = '';
        button.disabled = false;
    }
});
