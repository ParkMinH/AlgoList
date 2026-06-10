<script setup>
import { computed, ref, watch } from 'vue'

const props = defineProps({
  selectedItem: Object,
  username: String
})

// 풀이 목록
const solutions = ref([])
const selectedSolution = ref(null)
const isLoadingSolution = ref(false)
const solutionDetailError = ref('')

// 업로드 폼 데이터
const showUploadForm = ref(false)
const algorithm = ref('')
const type = ref('FIRST')
const language = ref('java')
const selectedFile = ref(null)
const fileError = ref('')
const errorMessage = ref('')
const isUploading = ref(false)
const fileInput = ref(null)

const allowedFileExtensions = {
  java: ['java', 'txt'],
  python: ['py', 'txt'],
  cpp: ['cpp', 'cc', 'cxx', 'txt']
}

const fileAccept = computed(() => {
  return allowedFileExtensions[language.value]
    .map(extension => `.${extension}`)
    .join(',')
})

function isAllowedFile(file) {
  const extension = file.name.split('.').pop()?.toLowerCase()

  return allowedFileExtensions[language.value].includes(extension)
}

function getAllowedExtensionsText() {
  return allowedFileExtensions[language.value]
    .map(extension => `.${extension}`)
    .join(', ')
}

function validateFile(file) {
  if (!file) {
    fileError.value = '파일을 선택해주세요.'
    return false
  }

  if (!isAllowedFile(file)) {
    fileError.value = `선택한 언어에서는 ${getAllowedExtensionsText()} 파일만 업로드할 수 있습니다.`
    return false
  }

  fileError.value = ''
  return true
}

function resetFileSelection() {
  selectedFile.value = null
  fileError.value = ''
  if (fileInput.value) {
    fileInput.value.value = ''
  }
}

async function fetchSolutions(userProblemId) {
  const response = await fetch(`/api/solutions/${userProblemId}`, {
    credentials: 'include' // 세션 쿠키
  })
  solutions.value = await response.json()
}

async function fetchSolutionDetail(solutionId) {
  solutionDetailError.value = ''
  selectedSolution.value = null

  try {
    isLoadingSolution.value = true
    const response = await fetch(`/api/solutions/detail/${solutionId}`, {
      credentials: 'include' // 세션 쿠키
    })

    if (!response.ok) {
      solutionDetailError.value = '풀이 상세 정보를 불러올 수 없습니다.'
      return
    }

    selectedSolution.value = await response.json()
  } catch (error) {
    console.error('풀이 상세 조회 실패:', error)
    solutionDetailError.value = '서버에 연결할 수 없습니다.'
  } finally {
    isLoadingSolution.value = false
  }
}

function toggleSolutionDetail(solutionId) {
  if (selectedSolution.value?.solutionId === solutionId) {
    selectedSolution.value = null
    solutionDetailError.value = ''
    return
  }

  fetchSolutionDetail(solutionId)
}

async function readErrorMessage(response, fallbackMessage) {
  try {
    const data = await response.json()
    return data.message || fallbackMessage
  } catch {
    return fallbackMessage
  }
}

// 문제가 바뀔 때마다 풀이 목록 다시 가져오기
watch(() => props.selectedItem, async (newItem) => {
  if (newItem) {
    try {
      await fetchSolutions(newItem.userProblemId)
      selectedSolution.value = null
      solutionDetailError.value = ''
    } catch (error) {
      console.error('풀이 목록 조회 실패:', error)
    }
  } else {
    solutions.value = []
    selectedSolution.value = null
    solutionDetailError.value = ''
  }
})

function handleFileChange(event) {
  errorMessage.value = ''
  const file = event.target.files[0]

  if (validateFile(file)) {
    selectedFile.value = file
    return
  }

  selectedFile.value = null
  event.target.value = ''
}

watch(language, () => {
  resetFileSelection()
})

function toggleUploadForm() {
  showUploadForm.value = !showUploadForm.value
  errorMessage.value = ''
  resetFileSelection()
}

// 파일 업로드
async function uploadFile() {
  errorMessage.value = ''

  if (!algorithm.value.trim()) {
    errorMessage.value = '풀이 정보를 모두 입력해주세요.'
    return
  }

  const file = selectedFile.value
  if (!validateFile(file)) return

  const code = await file.text()

  const solution = {
    algorithm: algorithm.value,
    type: type.value,
    language: language.value,
    fileName: file.name,
    code: code,
    userProblemId: props.selectedItem.userProblemId
  }

  try {
    isUploading.value = true
    const response = await fetch('/api/solutions', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(solution),
      credentials: 'include' // 세션 쿠키
    })
    if (!response.ok) {
      errorMessage.value = await readErrorMessage(response, '업로드에 실패했습니다.')
      return
    }

    await fetchSolutions(props.selectedItem.userProblemId)
    selectedSolution.value = null
    showUploadForm.value = false
    algorithm.value = ''
    type.value = 'FIRST'
    resetFileSelection()
  } catch (error) {
    console.error('업로드 실패:', error)
    errorMessage.value = '서버에 연결할 수 없습니다.'
  } finally {
    isUploading.value = false
  }
}

// 풀이 삭제
async function deleteSolution(id) {
  try {
    await fetch(`/api/solutions/${id}`, {
      method: 'DELETE',
      credentials: 'include' // 세션 쿠키
    })
    solutions.value = solutions.value.filter(s => s.solutionId !== id)
    if (selectedSolution.value?.solutionId === id) {
      selectedSolution.value = null
      solutionDetailError.value = ''
    }
  } catch (error) {
    console.error('삭제 실패:', error)
  }
}
</script>

<template>
  <div class="solution-manager" v-if="selectedItem">
    <div class="solution-header">
      <h3>풀이 관리</h3>
      <button @click="toggleUploadForm">+ 업로드</button>
    </div>

    <!-- 업로드 폼 -->
    <div v-if="showUploadForm" class="upload-form">
      <div class="form-row">
        <label>주요 알고리즘</label>
        <input v-model="algorithm" placeholder="예: BFS, DFS, DP..." />
      </div>
      <div class="form-row">
        <label>풀이 유형</label>
        <select v-model="type">
          <option value="FIRST">첫 시도</option>
          <option value="RECAP">복습</option>
          <option value="OPT">최적화</option>
        </select>
      </div>
      <div class="form-row">
        <label>언어</label>
        <select v-model="language">
          <option value="java">Java</option>
          <option value="python">Python</option>
          <option value="cpp">C++</option>
        </select>
      </div>
      <div class="form-row">
        <label>파일 선택</label>
        <input ref="fileInput" type="file" :accept="fileAccept" @change="handleFileChange" />
        <p v-if="fileError" class="file-error">{{ fileError }}</p>
      </div>
      <p v-if="errorMessage" class="error">{{ errorMessage }}</p>
      <button type="button" class="upload-btn" :disabled="isUploading" @click="uploadFile">
        {{ isUploading ? '업로드 중...' : '업로드' }}
      </button>
    </div>

    <!-- 풀이 목록 -->
    <div v-if="solutions.length > 0" class="solution-list">
      <div
        v-for="sol in solutions"
        :key="sol.solutionId"
        :class="['solution-item', { active: selectedSolution?.solutionId === sol.solutionId }]"
        @click="toggleSolutionDetail(sol.solutionId)"
      >
        <span class="solution-info">
          Main_{{ selectedItem.problem.number }}_{{ username }}_{{ sol.algorithm }}_{{ sol.type === 'FIRST' ? '첫시도' : sol.type === 'RECAP' ? '복습' : '최적화' }}.{{ sol.language === 'java' ? 'java' : sol.language === 'python' ? 'py' : 'cpp' }}
        </span>
        <button class="delete-btn" @click.stop="deleteSolution(sol.solutionId)">삭제</button>
      </div>
    </div>
    <p v-else class="no-solutions">등록된 풀이가 없습니다.</p>

    <!-- 풀이 상세 -->
    <div v-if="isLoadingSolution" class="solution-detail-status">불러오는 중...</div>
    <p v-else-if="solutionDetailError" class="error">{{ solutionDetailError }}</p>
    <div v-else-if="selectedSolution" class="solution-detail">
      <div class="solution-detail-header">
        <strong>
          Main_{{ selectedItem.problem.number }}_{{ username }}_{{ selectedSolution.algorithm }}_{{ selectedSolution.type === 'FIRST' ? '첫시도' : selectedSolution.type === 'RECAP' ? '복습' : '최적화' }}.{{ selectedSolution.language === 'java' ? 'java' : selectedSolution.language === 'python' ? 'py' : 'cpp' }}
        </strong>
      </div>
      <pre class="solution-code"><code>{{ selectedSolution.code }}</code></pre>
    </div>
  </div>
</template>

<style scoped>
.solution-manager {
  border-top: 1px solid #eee;
  padding: 20px 0;
}

.solution-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.solution-header h3 {
  font-size: 16px;
  color: #333;
}

.solution-header button {
  padding: 4px 12px;
  background: #4a90d9;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.upload-form {
  background: #f8f9fa;
  padding: 12px;
  border-radius: 8px;
  margin-bottom: 12px;
}

.form-row {
  margin-bottom: 8px;
}

.form-row label {
  display: block;
  font-size: 13px;
  color: #666;
  margin-bottom: 4px;
}

.form-row input,
.form-row select {
  width: 100%;
  padding: 6px 8px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
}

.file-error {
  margin: 4px 0 0;
  color: #e74c3c;
  font-size: 12px;
}

.error {
  color: #e74c3c;
  font-size: 13px;
  margin: 0 0 12px;
}

.upload-btn {
  width: 100%;
  padding: 6px 8px;
  background: #4a90d9;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.upload-btn:disabled {
  background: #b7c7d9;
  cursor: not-allowed;
}

.solution-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.solution-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  background: #f8f9fa;
  border-radius: 6px;
  cursor: pointer;
}

.solution-item.active {
  background: #d0e3ff;
}

.solution-info {
  font-size: 14px;
  color: #333;
}

.delete-btn {
  padding: 2px 8px;
  background: #e74c3c;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
}

.no-solutions {
  color: #999;
  font-size: 14px;
}

.solution-detail-status {
  margin-top: 12px;
  color: #666;
  font-size: 13px;
}

.solution-detail {
  margin-top: 12px;
  border: 1px solid #eee;
  border-radius: 6px;
  overflow: hidden;
}

.solution-detail-header {
  padding: 8px 12px;
  background: #f8f9fa;
  color: #333;
  font-size: 14px;
}

.solution-code {
  margin: 0;
  padding: 12px;
  max-height: 360px;
  overflow: auto;
  background: #1f2933;
  color: #f8f9fa;
  font-size: 13px;
  white-space: pre;
}
</style>
