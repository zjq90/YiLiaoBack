var YiliaoAdmin = {
    token: null,
    admin: null,
    contextPath: '',

    init: function() {
        this.token = localStorage.getItem('token');
        var adminStr = localStorage.getItem('admin');
        if (adminStr) {
            this.admin = JSON.parse(adminStr);
        }
        this.contextPath = location.pathname.substring(0, location.pathname.indexOf("/", 2));
        if (this.contextPath === "") this.contextPath = "/";
    },

    getToken: function() {
        return localStorage.getItem('token');
    },

    setToken: function(token) {
        localStorage.setItem('token', token);
        this.token = token;
    },

    getAdmin: function() {
        var adminStr = localStorage.getItem('admin');
        return adminStr ? JSON.parse(adminStr) : null;
    },

    setAdmin: function(admin) {
        localStorage.setItem('admin', JSON.stringify(admin));
        this.admin = admin;
    },

    clearAuth: function() {
        localStorage.removeItem('token');
        localStorage.removeItem('admin');
        this.token = null;
        this.admin = null;
    },

    isLoggedIn: function() {
        return !!this.getToken();
    },

    redirectToLogin: function() {
        window.location.href = this.contextPath + '/login.html';
    },

    redirectToIndex: function() {
        window.location.href = this.contextPath + '/index.html';
    },

    getApiUrl: function(url) {
        if (url.startsWith('http://') || url.startsWith('https://')) {
            return url;
        }
        return this.contextPath + url;
    },

    ajax: function(options) {
        var self = this;
        var xhr = new XMLHttpRequest();
        var url = options.url;
        var method = options.method || 'GET';
        var data = options.data || null;
        var success = options.success || function() {};
        var error = options.error || function() {};

        xhr.open(method, url, true);

        xhr.setRequestHeader('Content-Type', 'application/json');
        var token = self.getToken();
        if (token) {
            xhr.setRequestHeader('Authorization', 'Bearer ' + token);
        }

        xhr.onreadystatechange = function() {
            if (xhr.readyState === 4) {
                if (xhr.status === 200) {
                    try {
                        var response = JSON.parse(xhr.responseText);
                        success(response);
                    } catch (e) {
                        error({ message: '响应解析失败' });
                    }
                } else if (xhr.status === 401) {
                    self.clearAuth();
                    self.redirectToLogin();
                } else {
                    error({ status: xhr.status, message: '请求失败' });
                }
            }
        };

        if (data && typeof data === 'object') {
            xhr.send(JSON.stringify(data));
        } else {
            xhr.send();
        }
    },

    formatDate: function(date, format) {
        if (!date) return '';
        format = format || 'YYYY-MM-DD HH:mm:ss';

        var d = new Date(date);
        var year = d.getFullYear();
        var month = String(d.getMonth() + 1).padStart(2, '0');
        var day = String(d.getDate()).padStart(2, '0');
        var hour = String(d.getHours()).padStart(2, '0');
        var minute = String(d.getMinutes()).padStart(2, '0');
        var second = String(d.getSeconds()).padStart(2, '0');

        return format
            .replace('YYYY', year)
            .replace('MM', month)
            .replace('DD', day)
            .replace('HH', hour)
            .replace('mm', minute)
            .replace('ss', second);
    },

    showToast: function(message, type) {
        type = type || 'success';

        var toastContainer = document.querySelector('.toast-container');
        if (!toastContainer) {
            toastContainer = document.createElement('div');
            toastContainer.className = 'toast-container position-fixed bottom-0 end-0 p-3';
            document.body.appendChild(toastContainer);
        }

        var toastId = 'toast_' + Date.now();
        var toastHtml = `
            <div id="${toastId}" class="toast text-bg-${type === 'success' ? 'success' : 'danger'}" role="alert">
                <div class="toast-header">
                    <strong class="me-auto">${type === 'success' ? '成功' : '提示'}</strong>
                    <button type="button" class="btn-close" data-bs-dismiss="toast"></button>
                </div>
                <div class="toast-body">${message}</div>
            </div>
        `;

        toastContainer.insertAdjacentHTML('beforeend', toastHtml);

        var toastEl = document.getElementById(toastId);
        if (window.bootstrap && window.bootstrap.Toast) {
            var bsToast = new bootstrap.Toast(toastEl);
            bsToast.show();
        } else {
            toastEl.style.display = 'block';
            setTimeout(function() {
                toastEl.style.display = 'none';
            }, 3000);
        }
    },

    confirm: function(message, onConfirm, onCancel) {
        if (window.confirm(message)) {
            if (typeof onConfirm === 'function') {
                onConfirm();
            }
        } else {
            if (typeof onCancel === 'function') {
                onCancel();
            }
        }
    },

    debounce: function(func, wait) {
        var timeout;
        return function() {
            var context = this;
            var args = arguments;
            clearTimeout(timeout);
            timeout = setTimeout(function() {
                func.apply(context, args);
            }, wait);
        };
    },

    throttle: function(func, limit) {
        var inThrottle;
        return function() {
            var context = this;
            var args = arguments;
            if (!inThrottle) {
                func.apply(context, args);
                inThrottle = true;
                setTimeout(function() {
                    inThrottle = false;
                }, limit);
            }
        };
    }
};

YiliaoAdmin.init();

if (typeof axios !== 'undefined') {
    axios.interceptors.request.use(function(config) {
        var token = YiliaoAdmin.getToken();
        if (token) {
            config.headers.Authorization = 'Bearer ' + token;
        }
        if (config.url && !config.url.startsWith('http') && !config.url.startsWith(YiliaoAdmin.contextPath)) {
            config.url = YiliaoAdmin.contextPath + config.url;
        }
        return config;
    }, function(error) {
        return Promise.reject(error);
    });

    axios.interceptors.response.use(function(response) {
        return response;
    }, function(error) {
        if (error.response && error.response.status === 401) {
            YiliaoAdmin.clearAuth();
            YiliaoAdmin.redirectToLogin();
        }
        return Promise.reject(error);
    });
}