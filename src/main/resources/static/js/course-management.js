// Course Management - Enhanced JavaScript with Modern UI

let currentCourses = [];
let filteredCourses = [];

// Sample data - replace with actual API calls
const sampleCourses = [
    {
        id: 1,
        title: 'Tiếng Anh cơ bản cho người mới bắt đầu',
        code: 'ENG101',
        description: 'Khóa học tiếng Anh cơ bản dành cho người mới bắt đầu học ngôn ngữ này. Bao gồm các kỹ năng cơ bản: phát âm, từ vựng, ngữ pháp và giao tiếp hàng ngày.',
        difficulty: 'BEGINNER',
        status: 'ACTIVE',
        estimatedHours: 40,
        lessonCount: 20,
        imageUrl: '/image/book.png',
        createdAt: '2025-01-15',
        enrollmentCount: 156,
        completionRate: 78,
        rating: 4.5,
        language: 'Tiếng Anh'
    },
    {
        id: 2,
        title: 'Tiếng Anh giao tiếp trung cấp',
        code: 'ENG201',
        description: 'Nâng cao kỹ năng giao tiếp tiếng Anh trong các tình huống thực tế. Tập trung vào phát triển khả năng diễn đạt và hiểu sâu hơn.',
        difficulty: 'INTERMEDIATE',
        status: 'ACTIVE',
        estimatedHours: 60,
        lessonCount: 30,
        imageUrl: '/image/book.png',
        createdAt: '2025-01-10',
        enrollmentCount: 89,
        completionRate: 65,
        rating: 4.3,
        language: 'Tiếng Anh'
    },
    {
        id: 3,
        title: 'Tiếng Anh thương mại nâng cao',
        code: 'ENG301',
        description: 'Tiếng Anh chuyên ngành thương mại và kinh doanh quốc tế. Phù hợp cho người đi làm và sinh viên chuyên ngành kinh tế.',
        difficulty: 'ADVANCED',
        status: 'DRAFT',
        estimatedHours: 80,
        lessonCount: 40,
        imageUrl: '/image/book.png',
        createdAt: '2025-01-05',
        enrollmentCount: 0,
        completionRate: 0,
        rating: 0,
        language: 'Tiếng Anh'
    }
];

// Initialize
document.addEventListener('DOMContentLoaded', function() {
    loadCourses();
    setupEventListeners();
    updateStatistics();
});

function setupEventListeners() {
    // Search functionality
    document.getElementById('searchInput').addEventListener('input', function(e) {
        filterCourses();
    });
    
    // Filter tabs
    document.querySelectorAll('.filter-tab').forEach(btn => {
        btn.addEventListener('click', function() {
            document.querySelectorAll('.filter-tab').forEach(b => b.classList.remove('active'));
            this.classList.add('active');
            filterCourses();
        });
    });
    
    // Sort functionality
    document.getElementById('sortSelect').addEventListener('change', function() {
        sortCourses();
        renderCourses();
    });
    
    // Form submissions
    document.getElementById('createCourseForm').addEventListener('submit', function(e) {
        e.preventDefault();
        createCourse();
    });
    
    document.getElementById('editCourseForm').addEventListener('submit', function(e) {
        e.preventDefault();
        updateCourse();
    });
}

function loadCourses() {
    // Simulate API call
    currentCourses = [...sampleCourses];
    filteredCourses = [...currentCourses];
    renderCourses();
}

function filterCourses() {
    const searchTerm = document.getElementById('searchInput').value.toLowerCase();
    const activeFilter = document.querySelector('.filter-tab.active').dataset.filter;
    
    filteredCourses = currentCourses.filter(course => {
        const matchesSearch = course.title.toLowerCase().includes(searchTerm) ||
                           course.code.toLowerCase().includes(searchTerm) ||
                           course.description.toLowerCase().includes(searchTerm);
        
        let matchesFilter = true;
        switch(activeFilter) {
            case 'active':
                matchesFilter = course.status === 'ACTIVE';
                break;
            case 'draft':
                matchesFilter = course.status === 'DRAFT';
                break;
            case 'archived':
                matchesFilter = course.status === 'ARCHIVED';
                break;
            case 'beginner':
                matchesFilter = course.difficulty === 'BEGINNER';
                break;
            case 'intermediate':
                matchesFilter = course.difficulty === 'INTERMEDIATE';
                break;
            case 'advanced':
                matchesFilter = course.difficulty === 'ADVANCED';
                break;
        }
        
        return matchesSearch && matchesFilter;
    });
    
    renderCourses();
}

function sortCourses() {
    const sortBy = document.getElementById('sortSelect').value;
    
    filteredCourses.sort((a, b) => {
        switch(sortBy) {
            case 'name':
                return a.title.localeCompare(b.title);
            case 'difficulty':
                const difficultyOrder = { 'BEGINNER': 1, 'INTERMEDIATE': 2, 'ADVANCED': 3 };
                return difficultyOrder[a.difficulty] - difficultyOrder[b.difficulty];
            case 'status':
                return a.status.localeCompare(b.status);
            case 'created':
                return new Date(b.createdAt) - new Date(a.createdAt);
            case 'popularity':
                return b.enrollmentCount - a.enrollmentCount;
            default:
                return 0;
        }
    });
}

function renderCourses() {
    const container = document.getElementById('coursesList');
    
    if (filteredCourses.length === 0) {
        container.innerHTML = `
            <div class="text-center py-5">
                <div class="mb-4">
                    <i class="fas fa-search fa-3x text-muted"></i>
                </div>
                <h4 class="text-muted">Không tìm thấy khóa học nào</h4>
                <p class="text-muted">Thử thay đổi từ khóa tìm kiếm hoặc bộ lọc</p>
            </div>
        `;
        return;
    }
    
    container.innerHTML = filteredCourses.map(course => `
        <div class="course-card-modern">
            <div class="course-card-header-modern">
                <div class="d-flex justify-content-between align-items-start">
                    <div class="flex-grow-1">
                        <h3 class="course-title-modern mb-3">${course.title}</h3>
                        <p class="mb-3 opacity-75">
                            <i class="fas fa-hashtag me-2"></i>Mã: ${course.code}
                        </p>
                        <div class="mb-3">
                            <span class="badge-modern badge-difficulty">
                                <i class="fas fa-star me-1"></i>${getDifficultyDisplayName(course.difficulty)}
                            </span>
                            <span class="badge-modern badge-status ${course.status.toLowerCase()}">
                                <i class="fas fa-circle me-1"></i>${getStatusDisplayName(course.status)}
                            </span>
                        </div>
                    </div>
                    <div class="d-flex gap-2">
                        <button class="btn btn-modern warning" onclick="editCourse(${course.id})" title="Chỉnh sửa">
                            <i class="fas fa-edit"></i>
                        </button>
                        <button class="btn btn-modern info" onclick="duplicateCourse(${course.id})" title="Sao chép">
                            <i class="fas fa-copy"></i>
                        </button>
                        <button class="btn btn-modern danger" onclick="deleteCourse(${course.id})" title="Xóa">
                            <i class="fas fa-trash"></i>
                        </button>
                    </div>
                </div>
            </div>
            
            <div class="course-card-body-modern">
                <div class="row">
                    <div class="col-md-3 mb-4">
                        <div class="text-center">
                            <img src="${course.imageUrl}" alt="${course.title}" 
                                 class="img-fluid rounded" style="max-height: 200px; object-fit: cover;"
                                 onerror="this.src='/image/book.png'">
                        </div>
                    </div>
                    <div class="col-md-9">
                        <p class="text-muted mb-4" style="line-height: 1.6;">${course.description}</p>
                        
                        <div class="stats-grid-modern">
                            <div class="stat-item-modern">
                                <div class="stat-number-modern">${course.estimatedHours}</div>
                                <div class="stat-label-modern">Giờ học</div>
                            </div>
                            <div class="stat-item-modern">
                                <div class="stat-number-modern">${course.lessonCount}</div>
                                <div class="stat-label-modern">Bài học</div>
                            </div>
                            <div class="stat-item-modern">
                                <div class="stat-number-modern">${course.enrollmentCount}</div>
                                <div class="stat-label-modern">Học viên</div>
                            </div>
                            <div class="stat-item-modern">
                                <div class="stat-number-modern">${course.completionRate}%</div>
                                <div class="stat-label-modern">Hoàn thành</div>
                            </div>
                            <div class="stat-item-modern">
                                <div class="stat-number-modern">${course.rating}</div>
                                <div class="stat-label-modern">Đánh giá</div>
                            </div>
                        </div>
                        
                        <div class="d-flex justify-content-between align-items-center mt-4">
                            <div class="d-flex align-items-center text-muted">
                                <i class="fas fa-calendar-alt me-2"></i>
                                <small>Tạo ngày: ${formatDate(course.createdAt)}</small>
                            </div>
                            <div class="d-flex gap-2">
                                <button class="btn btn-modern primary" onclick="manageLessons(${course.id})">
                                    <i class="fas fa-book me-2"></i>Quản lý bài học
                                </button>
                                <button class="btn btn-modern success" onclick="viewAnalytics(${course.id})">
                                    <i class="fas fa-chart-bar me-2"></i>Thống kê
                                </button>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    `).join('');
    
    updateCounts();
}

function updateCounts() {
    document.getElementById('showingCount').textContent = filteredCourses.length;
    document.getElementById('totalCount').textContent = currentCourses.length;
}

function updateStatistics() {
    document.getElementById('totalCourses').textContent = currentCourses.length;
    document.getElementById('activeCourses').textContent = currentCourses.filter(c => c.status === 'ACTIVE').length;
    document.getElementById('draftCourses').textContent = currentCourses.filter(c => c.status === 'DRAFT').length;
    document.getElementById('totalLessons').textContent = currentCourses.reduce((sum, c) => sum + c.lessonCount, 0);
}

function getDifficultyDisplayName(difficulty) {
    const difficultyNames = {
        'BEGINNER': 'Cơ bản',
        'INTERMEDIATE': 'Trung cấp',
        'ADVANCED': 'Nâng cao'
    };
    return difficultyNames[difficulty] || difficulty;
}

function getStatusDisplayName(status) {
    const statusNames = {
        'ACTIVE': 'Hoạt động',
        'DRAFT': 'Nháp',
        'ARCHIVED': 'Lưu trữ'
    };
    return statusNames[status] || status;
}

function formatDate(dateString) {
    return new Date(dateString).toLocaleDateString('vi-VN');
}

function editCourse(courseId) {
    const course = currentCourses.find(c => c.id === courseId);
    if (course) {
        document.getElementById('editCourseId').value = course.id;
        document.getElementById('editTitle').value = course.title;
        document.getElementById('editCode').value = course.code;
        document.getElementById('editDifficulty').value = course.difficulty;
        document.getElementById('editStatus').value = course.status;
        document.getElementById('editDescription').value = course.description;
        document.getElementById('editEstimatedHours').value = course.estimatedHours;
        document.getElementById('editLessonCount').value = course.lessonCount;
        document.getElementById('editImageUrl').value = course.imageUrl;
        
        new bootstrap.Modal(document.getElementById('editCourseModal')).show();
    }
}

function duplicateCourse(courseId) {
    const course = currentCourses.find(c => c.id === courseId);
    if (course) {
        const duplicatedCourse = {
            ...course,
            id: Date.now(),
            title: `${course.title} (Bản sao)`,
            code: `${course.code}_COPY`,
            status: 'DRAFT',
            enrollmentCount: 0,
            completionRate: 0,
            rating: 0,
            createdAt: new Date().toISOString().split('T')[0]
        };
        
        currentCourses.push(duplicatedCourse);
        filterCourses();
        updateStatistics();
        
        showNotification('Khóa học đã được sao chép thành công!', 'success');
    }
}

function deleteCourse(courseId) {
    const course = currentCourses.find(c => c.id === courseId);
    if (course) {
        document.getElementById('deleteCourseName').textContent = course.title;
        
        const deleteModal = new bootstrap.Modal(document.getElementById('deleteCourseModal'));
        deleteModal.show();
        
        // Setup delete confirmation
        document.getElementById('confirmDelete').onclick = function() {
            currentCourses = currentCourses.filter(c => c.id !== courseId);
            filterCourses();
            updateStatistics();
            deleteModal.hide();
            
            showNotification('Khóa học đã được xóa thành công!', 'success');
        };
    }
}

function createCourse() {
    const formData = new FormData(document.getElementById('createCourseForm'));
    const courseData = Object.fromEntries(formData.entries());
    
    // Create course object
    const newCourse = {
        name: courseData.title,
        description: courseData.description,
        level: parseInt(courseData.difficulty) || 1,
        isActive: courseData.status === 'active',
        language: { id: 1 } // Default language ID
    };
    
    // Call backend API
    fetch('/admin/courses/create', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'X-CSRF-TOKEN': document.querySelector('meta[name="_csrf"]')?.getAttribute('content') || ''
        },
        body: JSON.stringify(newCourse)
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            // Add to frontend array
            const course = data.data;
            currentCourses.push({
                id: course.id,
                title: course.name,
                code: 'COURSE' + course.id,
                description: course.description,
                difficulty: course.level === 1 ? 'BEGINNER' : course.level === 2 ? 'INTERMEDIATE' : 'ADVANCED',
                status: course.isActive ? 'ACTIVE' : 'DRAFT',
                estimatedHours: parseInt(courseData.estimatedHours) || 0,
                lessonCount: parseInt(courseData.lessonCount) || 0,
                imageUrl: courseData.imageUrl || '/image/book.png',
                createdAt: new Date().toISOString().split('T')[0],
                enrollmentCount: 0,
                completionRate: 0,
                rating: 0,
                language: 'Tiếng Anh'
            });
        
            filterCourses();
            updateStatistics();
            
            // Close modal and reset form
            bootstrap.Modal.getInstance(document.getElementById('createCourseModal')).hide();
            document.getElementById('createCourseForm').reset();
            
            showNotification('Khóa học mới đã được tạo thành công!', 'success');
        } else {
            showNotification('Lỗi: ' + data.error, 'error');
        }
    })
    .catch(error => {
        console.error('Error:', error);
        showNotification('Lỗi khi tạo khóa học', 'error');
    });
}

function updateCourse() {
    const formData = new FormData(document.getElementById('editCourseForm'));
    const courseData = Object.fromEntries(formData.entries());
    
    const courseIndex = currentCourses.findIndex(c => c.id === parseInt(courseData.courseId));
    if (courseIndex !== -1) {
        currentCourses[courseIndex] = {
            ...currentCourses[courseIndex],
            title: courseData.title,
            code: courseData.code,
            description: courseData.description,
            difficulty: courseData.difficulty,
            status: courseData.status,
            estimatedHours: parseInt(courseData.estimatedHours) || 0,
            lessonCount: parseInt(courseData.lessonCount) || 0,
            imageUrl: courseData.imageUrl || '/image/book.png'
        };
        
        filterCourses();
        updateStatistics();
        
        // Close modal
        bootstrap.Modal.getInstance(document.getElementById('editCourseModal')).hide();
        
        showNotification('Khóa học đã được cập nhật thành công!', 'success');
    }
}

function manageLessons(courseId) {
    // Redirect to lesson management page
    window.location.href = `/admin/lessons?courseId=${courseId}`;
}

function viewAnalytics(courseId) {
    // Show analytics modal or redirect to analytics page
    showNotification('Tính năng thống kê đang được phát triển', 'info');
}

function showNotification(message, type) {
    // Enhanced notification system
    const alertClass = type === 'success' ? 'alert-success' : type === 'error' ? 'alert-danger' : 'alert-info';
    const iconClass = type === 'success' ? 'fas fa-check-circle' : type === 'error' ? 'fas fa-exclamation-circle' : 'fas fa-info-circle';
    
    const alert = document.createElement('div');
    alert.className = `alert ${alertClass} alert-dismissible fade show position-fixed`;
    alert.style.cssText = 'top: 20px; right: 20px; z-index: 9999; min-width: 350px; max-width: 500px; box-shadow: 0 10px 25px rgba(0,0,0,0.1); border-radius: 12px;';
    alert.innerHTML = `
        <div class="d-flex align-items-center">
            <i class="${iconClass} me-3 fa-lg"></i>
            <div class="flex-grow-1">
                <strong>${type === 'success' ? 'Thành công!' : type === 'error' ? 'Lỗi!' : 'Thông báo'}</strong>
                <div class="mt-1">${message}</div>
            </div>
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    `;
    
    document.body.appendChild(alert);
    
    // Auto-remove after 5 seconds
    setTimeout(() => {
        if (alert.parentNode) {
            alert.classList.remove('show');
            setTimeout(() => {
                if (alert.parentNode) {
                    alert.parentNode.removeChild(alert);
                }
            }, 150);
        }
    }, 5000);
}

// Add smooth scrolling and enhanced interactions
document.addEventListener('DOMContentLoaded', function() {
    // Smooth scroll to top when clicking on header
    document.querySelector('.course-header-hero').addEventListener('click', function() {
        window.scrollTo({ top: 0, behavior: 'smooth' });
    });
    
    // Add loading animation to buttons
    document.querySelectorAll('.btn-modern').forEach(btn => {
        btn.addEventListener('click', function() {
            if (!this.classList.contains('disabled')) {
                this.classList.add('disabled');
                const originalText = this.innerHTML;
                this.innerHTML = '<i class="fas fa-spinner fa-spin me-2"></i>Đang xử lý...';
                
                setTimeout(() => {
                    this.classList.remove('disabled');
                    this.innerHTML = originalText;
                }, 2000);
            }
        });
    });
});
