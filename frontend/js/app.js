// Global App Configuration
const API_BASE_URL = 'http://localhost:8080/api';

// Theme Management
function toggleTheme() {
    const currentTheme = localStorage.getItem('theme') || 'light';
    const newTheme = currentTheme === 'light' ? 'dark' : 'light';
    
    localStorage.setItem('theme', newTheme);
    document.documentElement.setAttribute('data-theme', newTheme);
    
    // Update theme button text
    const themeButton = document.querySelector('[onclick="toggleTheme()"]');
    if (themeButton) {
        themeButton.textContent = newTheme === 'light' ? '🌙' : '☀️';
    }
}

// Initialize theme on page load
function initializeTheme() {
    const savedTheme = localStorage.getItem('theme') || 'light';
    document.documentElement.setAttribute('data-theme', savedTheme);
    
    const themeButton = document.querySelector('[onclick="toggleTheme()"]');
    if (themeButton) {
        themeButton.textContent = savedTheme === 'light' ? '🌙' : '☀️';
    }
}

// Notification System
function showNotification(message, type = 'info', duration = 5000) {
    // Remove existing notifications
    const existingNotifications = document.querySelectorAll('.notification');
    existingNotifications.forEach(notification => notification.remove());
    
    // Create notification element
    const notification = document.createElement('div');
    notification.className = `notification ${type}`;
    notification.textContent = message;
    
    // Add to page
    document.body.appendChild(notification);
    
    // Auto remove after duration
    setTimeout(() => {
        if (notification.parentNode) {
            notification.remove();
        }
    }, duration);
    
    // Add click to dismiss
    notification.addEventListener('click', () => {
        notification.remove();
    });
}

// API Helper Functions
async function apiRequest(endpoint, options = {}) {
    const token = localStorage.getItem('token');
    
    const defaultOptions = {
        headers: {
            'Content-Type': 'application/json',
            ...(token && { 'Authorization': `Bearer ${token}` })
        }
    };
    
    const finalOptions = {
        ...defaultOptions,
        ...options,
        headers: {
            ...defaultOptions.headers,
            ...options.headers
        }
    };
    
    try {
        const response = await fetch(`${API_BASE_URL}${endpoint}`, finalOptions);
        
        if (!response.ok) {
            const errorData = await response.json().catch(() => ({}));
            throw new Error(errorData.error || `HTTP ${response.status}: ${response.statusText}`);
        }
        
        return await response.json();
    } catch (error) {
        console.error('API Request Error:', error);
        throw error;
    }
}

// Authentication Helpers
function isAuthenticated() {
    return !!localStorage.getItem('token');
}

function isAdmin() {
    return localStorage.getItem('role') === 'ROLE_ADMIN';
}

function isStudent() {
    return localStorage.getItem('role') === 'ROLE_STUDENT';
}

function redirectToLogin() {
    localStorage.clear();
    window.location.href = 'login.html';
}

// Form Validation
function validateEmail(email) {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return emailRegex.test(email);
}

function validatePhone(phone) {
    const phoneRegex = /^\d{11}$/;
    return phoneRegex.test(phone);
}

function validateStudentId(studentId) {
    const studentIdRegex = /^\d{7}$/;
    return studentIdRegex.test(studentId);
}

// Form Helper Functions
function serializeForm(form) {
    const formData = new FormData(form);
    const data = {};
    
    for (let [key, value] of formData.entries()) {
        data[key] = value;
    }
    
    return data;
}

function clearForm(form) {
    form.reset();
    // Clear any custom validation states
    const inputs = form.querySelectorAll('input, select, textarea');
    inputs.forEach(input => {
        input.classList.remove('error', 'success');
    });
}

// Modal Helper Functions
function showModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
        modal.style.display = 'block';
        document.body.style.overflow = 'hidden';
    }
}

function hideModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
        modal.style.display = 'none';
        document.body.style.overflow = 'auto';
    }
}

function closeModalOnClickOutside(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
        modal.addEventListener('click', (e) => {
            if (e.target === modal) {
                hideModal(modalId);
            }
        });
    }
}

// Loading States
function showLoading(elementId, message = 'Loading...') {
    const element = document.getElementById(elementId);
    if (element) {
        element.innerHTML = `<div class="loading">${message}</div>`;
    }
}

function hideLoading(elementId, content = '') {
    const element = document.getElementById(elementId);
    if (element) {
        element.innerHTML = content;
    }
}

// Data Formatting
function formatDate(dateString) {
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', {
        year: 'numeric',
        month: 'long',
        day: 'numeric'
    });
}

function formatDateTime(dateString) {
    const date = new Date(dateString);
    return date.toLocaleString('en-US', {
        year: 'numeric',
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    });
}

function formatCurrency(amount) {
    return new Intl.NumberFormat('en-US', {
        style: 'currency',
        currency: 'USD'
    }).format(amount);
}

// Student API Functions
const StudentAPI = {
    async getProfile() {
        return await apiRequest('/student/profile');
    },
    
    async updateProfile(profileData) {
        return await apiRequest('/student/profile', {
            method: 'PUT',
            body: JSON.stringify(profileData)
        });
    },
    
    async createGroup() {
        return await apiRequest('/student/groups', {
            method: 'POST'
        });
    },
    
    async joinGroup(groupId) {
        return await apiRequest(`/student/groups/${groupId}/join`, {
            method: 'POST'
        });
    },
    
    async leaveGroup(groupId) {
        return await apiRequest(`/student/groups/${groupId}/leave`, {
            method: 'POST'
        });
    },
    
    async submitRoomPreferences(groupId, preferences) {
        return await apiRequest(`/student/groups/${groupId}/preferences`, {
            method: 'POST',
            body: JSON.stringify(preferences)
        });
    },
    
    async getMyGroups() {
        return await apiRequest('/student/groups');
    },
    
    async getAllGroups() {
        return await apiRequest('/student/groups/all');
    },
    
    async createPayment(paymentData) {
        return await apiRequest('/student/payments', {
            method: 'POST',
            body: JSON.stringify(paymentData)
        });
    },
    
    async getMyPayments() {
        return await apiRequest('/student/payments');
    },
    
    async getNotices(searchTerm = '') {
        const endpoint = searchTerm ? 
            `/student/notices?search=${encodeURIComponent(searchTerm)}` :
            '/student/notices';
        return await apiRequest(endpoint);
    },
    
    async createComplaint(complaintData) {
        return await apiRequest('/student/complaints', {
            method: 'POST',
            body: JSON.stringify(complaintData)
        });
    },
    
    async getMyComplaints() {
        return await apiRequest('/student/complaints');
    }
};

// Admin API Functions
const AdminAPI = {
    async getDashboardStats() {
        return await apiRequest('/admin/dashboard/stats');
    },
    
    async getAllStudents() {
        return await apiRequest('/admin/students');
    },
    
    async getStudent(studentId) {
        return await apiRequest(`/admin/students/${studentId}`);
    },
    
    async updateStudentRoom(studentId, roomNumber) {
        return await apiRequest(`/admin/students/${studentId}/room?roomNumber=${roomNumber}`, {
            method: 'PUT'
        });
    },
    
    async clearStudentRoom(studentId) {
        return await apiRequest(`/admin/students/${studentId}/room`, {
            method: 'DELETE'
        });
    },
    
    async getAllGroups() {
        return await apiRequest('/admin/groups');
    },
    
    async getGroupsReadyForAllocation() {
        return await apiRequest('/admin/groups/ready-for-allocation');
    },
    
    async allocateRooms() {
        return await apiRequest('/admin/room-allocation/allocate', {
            method: 'POST'
        });
    },
    
    async clearAllRoomAssignments() {
        return await apiRequest('/admin/room-allocation/clear', {
            method: 'POST'
        });
    },
    
    async getAllPayments() {
        return await apiRequest('/admin/payments');
    },
    
    async getUnverifiedPayments() {
        return await apiRequest('/admin/payments/unverified');
    },
    
    async verifyPayment(paymentId) {
        return await apiRequest(`/admin/payments/${paymentId}/verify`, {
            method: 'POST'
        });
    },
    
    async createNotice(noticeData) {
        return await apiRequest('/admin/notices', {
            method: 'POST',
            body: JSON.stringify(noticeData)
        });
    },
    
    async updateNotice(noticeId, noticeData) {
        return await apiRequest(`/admin/notices/${noticeId}`, {
            method: 'PUT',
            body: JSON.stringify(noticeData)
        });
    },
    
    async deleteNotice(noticeId) {
        return await apiRequest(`/admin/notices/${noticeId}`, {
            method: 'DELETE'
        });
    },
    
    async getAllNotices(searchTerm = '') {
        // Use the new public endpoint that bypasses all authentication
        const url = searchTerm ? 
            `${API_BASE_URL}/public/notices?search=${encodeURIComponent(searchTerm)}` :
            `${API_BASE_URL}/public/notices`;
        
        const response = await fetch(url, {
            headers: {
                'Content-Type': 'application/json'
                // No Authorization header - completely public endpoint
            }
        });
        
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}: ${response.statusText}`);
        }
        
        return await response.json();
    },
    
    async getAllComplaints() {
        return await apiRequest('/admin/complaints');
    },
    
    async getPendingComplaints() {
        return await apiRequest('/admin/complaints/pending');
    },
    
    async resolveComplaint(complaintId) {
        return await apiRequest(`/admin/complaints/${complaintId}/resolve`, {
            method: 'POST'
        });
    }
};

// Auth API Functions
const AuthAPI = {
    async login(loginData) {
        return await apiRequest('/auth/login', {
            method: 'POST',
            body: JSON.stringify(loginData)
        });
    },
    
    async signupStudent(signupData) {
        return await apiRequest('/auth/signup/student', {
            method: 'POST',
            body: JSON.stringify(signupData)
        });
    }
};

// Error Handling
function handleApiError(error, defaultMessage = 'An error occurred') {
    console.error('API Error:', error);
    
    let message = defaultMessage;
    if (error.message) {
        message = error.message;
    }
    
    showNotification(message, 'error');
}

// Utility Functions
function debounce(func, wait) {
    let timeout;
    return function executedFunction(...args) {
        const later = () => {
            clearTimeout(timeout);
            func(...args);
        };
        clearTimeout(timeout);
        timeout = setTimeout(later, wait);
    };
}

function throttle(func, limit) {
    let inThrottle;
    return function() {
        const args = arguments;
        const context = this;
        if (!inThrottle) {
            func.apply(context, args);
            inThrottle = true;
            setTimeout(() => inThrottle = false, limit);
        }
    };
}

// Search functionality
function createSearchHandler(searchFunction, delay = 300) {
    return debounce(async (searchTerm) => {
        try {
            await searchFunction(searchTerm);
        } catch (error) {
            handleApiError(error, 'Search failed');
        }
    }, delay);
}

// Table sorting
function sortTable(tableId, columnIndex, isNumeric = false) {
    const table = document.getElementById(tableId);
    if (!table) return;
    
    const tbody = table.querySelector('tbody');
    if (!tbody) return;
    
    const rows = Array.from(tbody.querySelectorAll('tr'));
    const isAscending = table.getAttribute('data-sort-direction') !== 'asc';
    
    rows.sort((a, b) => {
        const aVal = a.cells[columnIndex].textContent.trim();
        const bVal = b.cells[columnIndex].textContent.trim();
        
        if (isNumeric) {
            return isAscending ? 
                parseFloat(aVal) - parseFloat(bVal) : 
                parseFloat(bVal) - parseFloat(aVal);
        } else {
            return isAscending ? 
                aVal.localeCompare(bVal) : 
                bVal.localeCompare(aVal);
        }
    });
    
    rows.forEach(row => tbody.appendChild(row));
    table.setAttribute('data-sort-direction', isAscending ? 'asc' : 'desc');
}

// Pagination
function createPagination(containerId, currentPage, totalPages, onPageChange) {
    const container = document.getElementById(containerId);
    if (!container) return;
    
    let paginationHtml = '<div class="pagination">';
    
    // Previous button
    if (currentPage > 1) {
        paginationHtml += `<button onclick="onPageChange(${currentPage - 1})" class="btn btn-outline">Previous</button>`;
    }
    
    // Page numbers
    const startPage = Math.max(1, currentPage - 2);
    const endPage = Math.min(totalPages, currentPage + 2);
    
    for (let i = startPage; i <= endPage; i++) {
        const isActive = i === currentPage ? 'btn-primary' : 'btn-outline';
        paginationHtml += `<button onclick="onPageChange(${i})" class="btn ${isActive}">${i}</button>`;
    }
    
    // Next button
    if (currentPage < totalPages) {
        paginationHtml += `<button onclick="onPageChange(${currentPage + 1})" class="btn btn-outline">Next</button>`;
    }
    
    paginationHtml += '</div>';
    container.innerHTML = paginationHtml;
}

// Initialize app when DOM is loaded
document.addEventListener('DOMContentLoaded', function() {
    initializeTheme();
    
    // Add click outside handlers for all modals
    const modals = document.querySelectorAll('.modal');
    modals.forEach(modal => {
        modal.addEventListener('click', (e) => {
            if (e.target === modal) {
                modal.style.display = 'none';
                document.body.style.overflow = 'auto';
            }
        });
    });
    
    // Add escape key handler for modals
    document.addEventListener('keydown', (e) => {
        if (e.key === 'Escape') {
            const openModal = document.querySelector('.modal[style*="block"]');
            if (openModal) {
                openModal.style.display = 'none';
                document.body.style.overflow = 'auto';
            }
        }
    });
});

// Export for use in other scripts
window.App = {
    showNotification,
    apiRequest,
    StudentAPI,
    AdminAPI,
    AuthAPI,
    handleApiError,
    validateEmail,
    validatePhone,
    validateStudentId,
    formatDate,
    formatDateTime,
    formatCurrency,
    isAuthenticated,
    isAdmin,
    isStudent,
    redirectToLogin
};

