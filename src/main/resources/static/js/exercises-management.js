// Exercises Management - Enhanced JavaScript with Modern UI
document.addEventListener('DOMContentLoaded', function() {
    // Global variables
    let currentExercises = [];
    let filteredExercises = [];
    let currentDeleteExerciseId = null;

    // Sample data for demonstration
    const sampleExercises = [
        {
            id: 1,
            question: "What does 'Hello' mean?",
            instruction: "Choose the correct meaning",
            type: "MULTIPLE_CHOICE",
            lessonId: 1,
            lessonTitle: "Greetings",
            courseName: "Basic English",
            orderNumber: 1,
            isActive: true,
            createdAt: "2025-08-10T10:00:00Z",
            options: [
                { text: "A greeting", isCorrect: true },
                { text: "A farewell", isCorrect: false },
                { text: "A question", isCorrect: false }
            ]
        },
        {
            id: 2,
            question: "Complete: 'Good ___ morning'",
            instruction: "Fill in the blank",
            type: "FILL_BLANK",
            lessonId: 1,
            lessonTitle: "Greetings",
            courseName: "Basic English",
            orderNumber: 2,
            isActive: true,
            createdAt: "2025-08-10T10:30:00Z",
            correctAnswer: "morning"
        },
        {
            id: 3,
            question: "Is 'Goodbye' a greeting?",
            instruction: "Select true or false",
            type: "TRUE_FALSE",
            lessonId: 2,
            lessonTitle: "Farewells",
            courseName: "Basic English",
            orderNumber: 1,
            isActive: false,
            createdAt: "2025-08-10T11:00:00Z",
            correctAnswer: false
        }
    ];

    // Sample lessons for dropdown
    const sampleLessons = [
        { id: 1, title: "Greetings", courseName: "Basic English" },
        { id: 2, title: "Farewells", courseName: "Basic English" },
        { id: 3, title: "Numbers", courseName: "Basic English" },
        { id: 4, title: "Colors", courseName: "Basic English" }
    ];

    // Initialize page
    loadExercises();
    setupEventListeners();
    updateStatistics();
    populateLessonDropdowns();
    
    // Expose functions to global scope for onclick handlers
    window.editExerciseInternal = editExercise;
    window.duplicateExerciseInternal = duplicateExercise;
    window.toggleExerciseStatusInternal = toggleExerciseStatus;
    window.deleteExerciseInternal = deleteExercise;

    function loadExercises() {
        currentExercises = [...sampleExercises];
        filteredExercises = [...sampleExercises];
        renderExercises();
    }

    function setupEventListeners() {
        // Search functionality
        const searchInput = document.getElementById('searchInput');
        if (searchInput) {
            searchInput.addEventListener('input', filterExercises);
        }

        // Filter tabs
        const filterTabs = document.querySelectorAll('.filter-tab');
        filterTabs.forEach(tab => {
            tab.addEventListener('click', function() {
                filterTabs.forEach(t => t.classList.remove('active'));
                this.classList.add('active');
                filterExercises();
            });
        });

        // Sort functionality
        const sortSelect = document.getElementById('sortSelect');
        if (sortSelect) {
            sortSelect.addEventListener('change', function() {
                sortExercises();
                renderExercises();
            });
        }

        // Form submissions
        const createExerciseForm = document.getElementById('createExerciseForm');
        if (createExerciseForm) {
            createExerciseForm.addEventListener('submit', createExercise);
        }

        const editExerciseForm = document.getElementById('editExerciseForm');
        if (editExerciseForm) {
            editExerciseForm.addEventListener('submit', updateExercise);
        }

        // Delete confirmation
        const confirmDeleteBtn = document.getElementById('confirmDelete');
        if (confirmDeleteBtn) {
            confirmDeleteBtn.addEventListener('click', confirmDeleteExercise);
        }

        // Smooth scrolling for header
        document.querySelector('.course-header-hero').addEventListener('click', function() {
            window.scrollTo({ top: 0, behavior: 'smooth' });
        });

        // Button loading animation
        document.addEventListener('click', function(e) {
            if (e.target.classList.contains('btn-modern')) {
                e.target.classList.add('loading');
                setTimeout(() => e.target.classList.remove('loading'), 1000);
            }
        });
    }

    function filterExercises() {
        const searchTerm = document.getElementById('searchInput')?.value.toLowerCase() || '';
        const activeFilter = document.querySelector('.filter-tab.active')?.dataset.filter || 'all';

        filteredExercises = currentExercises.filter(exercise => {
            const matchesSearch = exercise.question.toLowerCase().includes(searchTerm) ||
                                exercise.instruction.toLowerCase().includes(searchTerm) ||
                                exercise.lessonTitle.toLowerCase().includes(searchTerm) ||
                                exercise.courseName.toLowerCase().includes(searchTerm);

            let matchesFilter = true;
            switch (activeFilter) {
                case 'active':
                    matchesFilter = exercise.isActive;
                    break;
                case 'draft':
                    matchesFilter = !exercise.isActive;
                    break;
                case 'multiple-choice':
                    matchesFilter = exercise.type === 'MULTIPLE_CHOICE';
                    break;
                case 'fill-blank':
                    matchesFilter = exercise.type === 'FILL_BLANK';
                    break;
            }

            return matchesSearch && matchesFilter;
        });

        renderExercises();
    }

    function sortExercises() {
        const sortBy = document.getElementById('sortSelect')?.value || 'newest';

        filteredExercises.sort((a, b) => {
            switch (sortBy) {
                case 'newest':
                    return new Date(b.createdAt) - new Date(a.createdAt);
                case 'oldest':
                    return new Date(a.createdAt) - new Date(b.createdAt);
                case 'name':
                    return a.question.localeCompare(b.question);
                case 'type':
                    return a.type.localeCompare(b.type);
                default:
                    return 0;
            }
        });
    }

    function renderExercises() {
        const exercisesList = document.getElementById('exercisesList');
        if (!exercisesList) return;

        if (filteredExercises.length === 0) {
            exercisesList.innerHTML = `
                <div class="text-center py-5">
                    <i class="fas fa-search fa-3x text-muted mb-3"></i>
                    <h5 class="text-muted">Không tìm thấy bài tập nào</h5>
                    <p class="text-muted">Thử thay đổi từ khóa tìm kiếm hoặc bộ lọc</p>
                </div>
            `;
            return;
        }

        const exercisesHTML = filteredExercises.map(exercise => `
            <div class="col-md-6 mb-4">
                <div class="course-card-modern">
                    <div class="course-card-header-modern">
                        <div class="d-flex justify-content-between align-items-start">
                            <div>
                                <h5 class="course-title-modern">${escapeHtml(exercise.question)}</h5>
                                <p class="text-muted mb-2">${escapeHtml(exercise.instruction || '')}</p>
                            </div>
                            <div class="d-flex gap-2">
                                <span class="badge-modern ${exercise.isActive ? 'success' : 'warning'}">
                                    ${exercise.isActive ? 'Đang hoạt động' : 'Bản nháp'}
                                </span>
                                <span class="badge-modern info">
                                    ${getTypeDisplayName(exercise.type)}
                                </span>
                            </div>
                        </div>
                    </div>
                    
                    <div class="course-card-body-modern">
                        <div class="stats-grid-modern">
                            <div class="stat-item-modern">
                                <i class="fas fa-book text-primary"></i>
                                <span>${escapeHtml(exercise.lessonTitle)}</span>
                            </div>
                            <div class="stat-item-modern">
                                <i class="fas fa-graduation-cap text-success"></i>
                                <span>${escapeHtml(exercise.courseName)}</span>
                            </div>
                            <div class="stat-item-modern">
                                <i class="fas fa-sort-numeric-up text-info"></i>
                                <span>Thứ tự: ${exercise.orderNumber}</span>
                            </div>
                            <div class="stat-item-modern">
                                <i class="fas fa-calendar text-warning"></i>
                                <span>${formatDate(exercise.createdAt)}</span>
                            </div>
                        </div>
                        
                        <div class="mt-3 d-flex gap-2 flex-wrap">
                            <button class="btn btn-modern primary" onclick="editExercise(${exercise.id})">
                                <i class="fas fa-edit me-2"></i>Chỉnh sửa
                            </button>
                            <button class="btn btn-modern info" onclick="duplicateExercise(${exercise.id})">
                                <i class="fas fa-copy me-2"></i>Nhân bản
                            </button>
                            <button class="btn btn-modern warning" onclick="toggleExerciseStatus(${exercise.id})">
                                <i class="fas fa-${exercise.isActive ? 'pause' : 'play'} me-2"></i>
                                ${exercise.isActive ? 'Tạm dừng' : 'Kích hoạt'}
                            </button>
                            <button class="btn btn-modern danger" onclick="deleteExercise(${exercise.id})">
                                <i class="fas fa-trash me-2"></i>Xóa
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        `).join('');

        exercisesList.innerHTML = exercisesHTML;
        updateCounts();
    }

    function updateCounts() {
        const showingCount = document.getElementById('showingCount');
        const totalCount = document.getElementById('totalCount');
        
        if (showingCount) showingCount.textContent = filteredExercises.length;
        if (totalCount) totalCount.textContent = currentExercises.length;
    }

    function updateStatistics() {
        const totalExercises = document.getElementById('totalExercises');
        const activeExercises = document.getElementById('activeExercises');
        const draftExercises = document.getElementById('draftExercises');
        const totalLessons = document.getElementById('totalLessons');

        if (totalExercises) totalExercises.textContent = currentExercises.length;
        if (activeExercises) activeExercises.textContent = currentExercises.filter(e => e.isActive).length;
        if (draftExercises) draftExercises.textContent = currentExercises.filter(e => !e.isActive).length;
        if (totalLessons) totalLessons.textContent = sampleLessons.length;
    }

    function populateLessonDropdowns() {
        const lessonDropdowns = document.querySelectorAll('select[name="lessonId"]');
        lessonDropdowns.forEach(dropdown => {
            dropdown.innerHTML = '<option value="">Chọn bài học</option>' +
                sampleLessons.map(lesson => 
                    `<option value="${lesson.id}">${lesson.title} - ${lesson.courseName}</option>`
                ).join('');
        });
    }

    // CRUD Operations
    function createExercise(event) {
        event.preventDefault();
        const formData = new FormData(event.target);
        
        const newExercise = {
            id: Date.now(),
            question: formData.get('question'),
            instruction: formData.get('instruction'),
            type: formData.get('type'),
            lessonId: parseInt(formData.get('lessonId')),
            lessonTitle: sampleLessons.find(l => l.id === parseInt(formData.get('lessonId')))?.title || '',
            courseName: sampleLessons.find(l => l.id === parseInt(formData.get('lessonId')))?.courseName || '',
            orderNumber: parseInt(formData.get('orderNumber')) || 1,
            isActive: formData.get('isActive') === 'on',
            createdAt: new Date().toISOString()
        };

        // Simulate API call
        fetch('/admin/exercises/create', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(newExercise)
        }).then(response => response.json())
        .then(data => {
            if (data.success) {
                currentExercises.unshift(newExercise);
                filterExercises();
                updateStatistics();
                showNotification('Tạo bài tập thành công!', 'success');
                bootstrap.Modal.getInstance(document.getElementById('createExerciseModal')).hide();
                event.target.reset();
            } else {
                showNotification('Lỗi khi tạo bài tập: ' + data.message, 'error');
            }
        }).catch(error => {
            console.error('Error:', error);
            // Fallback to local update for demo
            currentExercises.unshift(newExercise);
            filterExercises();
            updateStatistics();
            showNotification('Tạo bài tập thành công!', 'success');
            bootstrap.Modal.getInstance(document.getElementById('createExerciseModal')).hide();
            event.target.reset();
        });
    }

    function editExercise(exerciseId) {
        const exercise = currentExercises.find(e => e.id === exerciseId);
        if (!exercise) return;

        const form = document.getElementById('editExerciseForm');
        form.querySelector('input[name="id"]').value = exercise.id;
        form.querySelector('input[name="question"]').value = exercise.question;
        form.querySelector('textarea[name="instruction"]').value = exercise.instruction || '';
        form.querySelector('select[name="type"]').value = exercise.type;
        form.querySelector('select[name="lessonId"]').value = exercise.lessonId;
        form.querySelector('input[name="orderNumber"]').value = exercise.orderNumber;
        form.querySelector('input[name="isActive"]').checked = exercise.isActive;

        const editModal = new bootstrap.Modal(document.getElementById('editExerciseModal'));
        editModal.show();
    }

    function updateExercise(event) {
        event.preventDefault();
        const formData = new FormData(event.target);
        const exerciseId = parseInt(formData.get('id'));

        const exerciseIndex = currentExercises.findIndex(e => e.id === exerciseId);
        if (exerciseIndex === -1) return;

        const updatedExercise = {
            ...currentExercises[exerciseIndex],
            question: formData.get('question'),
            instruction: formData.get('instruction'),
            type: formData.get('type'),
            lessonId: parseInt(formData.get('lessonId')),
            lessonTitle: sampleLessons.find(l => l.id === parseInt(formData.get('lessonId')))?.title || '',
            courseName: sampleLessons.find(l => l.id === parseInt(formData.get('lessonId')))?.courseName || '',
            orderNumber: parseInt(formData.get('orderNumber')) || 1,
            isActive: formData.get('isActive') === 'on'
        };

        currentExercises[exerciseIndex] = updatedExercise;
        filterExercises();
        updateStatistics();
        showNotification('Cập nhật bài tập thành công!', 'success');
        
        bootstrap.Modal.getInstance(document.getElementById('editExerciseModal')).hide();
    }

    function duplicateExercise(exerciseId) {
        const exercise = currentExercises.find(e => e.id === exerciseId);
        if (!exercise) return;

        const duplicatedExercise = {
            ...exercise,
            id: Date.now(),
            question: exercise.question + ' (Bản sao)',
            createdAt: new Date().toISOString()
        };

        currentExercises.unshift(duplicatedExercise);
        filterExercises();
        updateStatistics();
        showNotification('Nhân bản bài tập thành công!', 'success');
    }

    function toggleExerciseStatus(exerciseId) {
        const exercise = currentExercises.find(e => e.id === exerciseId);
        if (!exercise) return;

        exercise.isActive = !exercise.isActive;
        filterExercises();
        updateStatistics();
        showNotification(
            exercise.isActive ? 'Kích hoạt bài tập thành công!' : 'Tạm dừng bài tập thành công!',
            'success'
        );
    }

    function deleteExercise(exerciseId) {
        const exercise = currentExercises.find(e => e.id === exerciseId);
        if (!exercise) return;

        currentDeleteExerciseId = exerciseId;
        document.getElementById('deleteExerciseName').textContent = exercise.question;
        
        const deleteModal = new bootstrap.Modal(document.getElementById('deleteExerciseModal'));
        deleteModal.show();
    }

    function confirmDeleteExercise() {
        if (currentDeleteExerciseId === null) return;

        const exerciseIndex = currentExercises.findIndex(e => e.id === currentDeleteExerciseId);
        if (exerciseIndex === -1) return;

        currentExercises.splice(exerciseIndex, 1);
        filterExercises();
        updateStatistics();
        showNotification('Xóa bài tập thành công!', 'success');
        
        bootstrap.Modal.getInstance(document.getElementById('deleteExerciseModal')).hide();
        currentDeleteExerciseId = null;
    }

    // Helper functions
    function getTypeDisplayName(type) {
        const typeMap = {
            'MULTIPLE_CHOICE': 'Trắc nghiệm',
            'FILL_BLANK': 'Điền từ',
            'TRUE_FALSE': 'Đúng/Sai',
            'MATCHING': 'Nối câu'
        };
        return typeMap[type] || type;
    }

    function formatDate(dateString) {
        const date = new Date(dateString);
        return date.toLocaleDateString('vi-VN', {
            year: 'numeric',
            month: 'short',
            day: 'numeric'
        });
    }

    function escapeHtml(text) {
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }

    function showNotification(message, type = 'info') {
        const notification = document.createElement('div');
        notification.className = `alert alert-${type === 'error' ? 'danger' : type} alert-dismissible fade show position-fixed`;
        notification.style.cssText = 'top: 20px; right: 20px; z-index: 9999; min-width: 300px;';
        notification.innerHTML = `
            <i class="fas fa-${type === 'success' ? 'check-circle' : type === 'error' ? 'exclamation-circle' : 'info-circle'} me-2"></i>
            <strong>${type === 'success' ? 'Thành công!' : type === 'error' ? 'Lỗi!' : 'Thông báo'}</strong> ${message}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        `;

        document.body.appendChild(notification);

        // Auto remove after 5 seconds
        setTimeout(() => {
            if (notification.parentNode) {
                notification.remove();
            }
        }, 5000);
    }
});

// Global functions for onclick handlers
function editExercise(exerciseId) {
    // Find the function in the global scope or call it directly
    if (typeof window.editExerciseInternal === 'function') {
        window.editExerciseInternal(exerciseId);
    }
}

function duplicateExercise(exerciseId) {
    if (typeof window.duplicateExerciseInternal === 'function') {
        window.duplicateExerciseInternal(exerciseId);
    }
}

function toggleExerciseStatus(exerciseId) {
    if (typeof window.toggleExerciseStatusInternal === 'function') {
        window.toggleExerciseStatusInternal(exerciseId);
    }
}

function deleteExercise(exerciseId) {
    if (typeof window.deleteExerciseInternal === 'function') {
        window.deleteExerciseInternal(exerciseId);
    }
}
