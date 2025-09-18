<<<<<<< HEAD
import StoreManage from '@/components/owner/StoreManage'

export default function StoreManagePage() {
  return <StoreManage />
}
=======
'use client'
import StoreManage from '@/components/owner/StoreManage'
import { Suspense } from 'react'

export default function StoreManagePage() {
  return (
    <Suspense fallback={<div />}>
      <StoreManage />
    </Suspense>
  )
}
>>>>>>> 961b31056ff3d5a28e61c3921893419a9d42e31a
