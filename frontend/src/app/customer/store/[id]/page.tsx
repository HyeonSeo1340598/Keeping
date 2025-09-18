'use client'
import { StoreDetailPage } from '@/components/customer/store/StoreDetail'
<<<<<<< HEAD

export default function Page({ params }: { params: { id: string } }) {
=======
import { useParams } from 'next/navigation'

export default function Page() {
  const { id } = useParams<{ id: string }>()
>>>>>>> 961b31056ff3d5a28e61c3921893419a9d42e31a
  return <StoreDetailPage />
}
