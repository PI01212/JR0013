import request from '@/utils/request'

export function userLogin(account, password) {
    return request({
        url: '/user/login',
        method: 'post',
        headers: {
            'Content-Type': 'application/json',
            isToken: false
          },
        data: { account, password }
    })
}

export function userRegister(username, account, password, role) {
    return request({
        url: '/user/register',
        method: 'post',
        headers: {
            'Content-Type': 'application/json'
        },
        data: {
            username,
            account,
            password,
            role
        }
    })
}

export function getUserInfo() {
    return request({
        url: '/user/info',
        method: 'get'
    })
}

export function updateUserInfo(data) {
    return request({
        url: '/user/info',
        method: 'put',
        headers: {
            'Content-Type': 'application/json'
        },
        data
    })
}

export function changePassword(oldPassword, newPassword) {
    return request({
        url: '/user/changePassword',
        method: 'post',
        headers: {
            'Content-Type': 'application/json'
        },
        data: {
            oldPassword,
            newPassword
        }
    })
}
