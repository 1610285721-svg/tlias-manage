import axios from 'axios'
import router from '../router'

//创建axios实例
const request = axios.create({
  baseURL: '/api',
  timeout: 600000
})

//axios的请求 request 拦截器
request.interceptors.request.use(
  
  (config) => {
    const loginUser = JSON.parse(localStorage.getItem('loginUser'))
    if(loginUser && loginUser.token){
      config.headers.token = loginUser.token;
    }return config
  },
  (error) => {
    //对请求错误做些什么
    return Promise.reject(error)
  }
)


//axios的响应 reponse 拦截器
request.interceptors.response.use(
  (response) => {
    return response.data
  },
  (error) => {
    if(error.response.status == 401){
      //提示信息
      alert('登录信息已过期，请重新登录')
      //跳转
      router.push('/login')
    return Promise.reject(error)}
  }
)

export default request