import { createRouter, createWebHistory } from 'vue-router'
import Dashboard from '../views/Dashboard.vue'
import ParkingMap from '../views/ParkingMap.vue'
import VehicleManage from '../views/VehicleManage.vue'
import ReservationManage from '../views/ReservationManage.vue'
import BlacklistManage from '../views/BlacklistManage.vue'
import Records from '../views/Records.vue'

const routes = [
  { path: '/', redirect: '/dashboard' },
  { path: '/dashboard', component: Dashboard, name: '数据统计' },
  { path: '/parking-map', component: ParkingMap, name: '车位地图' },
  { path: '/vehicle', component: VehicleManage, name: '车辆管理' },
  { path: '/reservation', component: ReservationManage, name: '预约管理' },
  { path: '/blacklist', component: BlacklistManage, name: '黑名单管理' },
  { path: '/records', component: Records, name: '停车记录' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
