import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useQuestionStore = defineStore('question', () => {
  const currentQuestion = ref(null)
  const questionList = ref([])
  const total = ref(0)
  
  const setCurrentQuestion = (question) => {
    currentQuestion.value = question
  }
  
  const setQuestionList = (list, total_count) => {
    questionList.value = list
    total.value = total_count
  }
  
  return {
    currentQuestion,
    questionList,
    total,
    setCurrentQuestion,
    setQuestionList
  }
})
