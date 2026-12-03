import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { http } from "./http";

export interface Product {
    id: number;
    sku: string;
    name: string;
    description: string;
    price: number;
}

export interface Page<T> {
    items: T[];
    page: number;
    size: number;
    total: number;
}

export type OrderStatus = "PENDING" | "CONFIRMED" | "REJECTED" | "SHIPPED" | "CANCELLED";

export interface Order {
    id: number;
    status: OrderStatus;
    total: number;
    createdAt: string;
    lines: { productId: number; name: string; unitPrice: number; qty: number }[];
}

export interface CreateOrder {
    items: { productId: number; qty: number }[];
}

export const useProducts = () =>
    useQuery({
        queryKey: ["products"],
        queryFn: async () => (await http.get<Page<Product>>("/products", { params: { page: 0, size: 20 } })).data,
        staleTime: 2 * 60_000, // browser-side cache layer on top of the Redis cache
    });

export const useOrders = () =>
    useQuery({
        queryKey: ["orders"],
        queryFn: async () => (await http.get<Order[]>("/orders")).data,
    });

export const useCreateOrder = () => {
    const queryClient = useQueryClient();
    return useMutation({
        // The caller creates one Idempotency-Key per checkout attempt, so a double click or a retry
        // returns the same order instead of creating a second one.
        mutationFn: async ({ request, key }: { request: CreateOrder; key: string }) =>
            (await http.post<Order>("/orders", request, { headers: { "Idempotency-Key": key } })).data,
        onSuccess: () => queryClient.invalidateQueries({ queryKey: ["orders"] }),
    });
};
