export interface Favorite {
  id: number;
  userId: number;
  productId: number;
  createdAt: string;
  product?: {
    id: number;
    title: string;
    price: number;
    imageUrl: string;
    status: string;
  };
}
