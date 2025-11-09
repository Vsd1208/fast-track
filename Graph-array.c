#include <stdio.h>
#include <stdbool.h>

#define MAX 20

void buildGraph(int n, int edges[][2], int edgeCount, bool directed, int M[MAX][MAX], int Adj[MAX][MAX], int count[MAX])
{
    for (int i = 1; i <= n; i++)
    {
        count[i] = 0;
        for (int j = 1; j <= n; j++)
        {
            M[i][j] = 0;
            Adj[i][j] = 0;
        }
    }
    // Building adjacency matrix and list
    for (int i = 0; i < edgeCount; i++)
    {
        int u = edges[i][0];
        int v = edges[i][1];
        M[u][v] = 1;
        Adj[u][++count[u]] = v;
        if (!directed)
        {
            M[v][u] = 1;
            Adj[v][++count[v]] = u;
        }
    }
    // Sorting adjacency lists
    for (int i = 0; i <= n; i++)
    {
        for (int j = 0; j < count[i] - 1; j++)
        {
            for (int k = j + 1; k < count[i]; k++)
            {
                if (Adj[i][j] > Adj[i][k])
                {
                    int temp = Adj[i][j];
                    Adj[i][j] = Adj[i][k];
                    Adj[i][k] = temp;
                }
            }
        }
    }
}
// BFS Traversal
void BFS(int Adj[MAX][MAX], int count[MAX], int n, int s)
{
    bool visited[MAX] = {false};
    int queue[MAX], front = 0, rear = 0;
    visited[s] = true;
    queue[rear++] = s;
    while (front < rear)
    {
        int u = queue[front++];
        printf("%d ", u);
        for (int i = 1; i <= count[u]; i++)
        {
            int v = Adj[u][i];
            if (!visited[v])
            {
                visited[v] = true;
                queue[rear++] = v;
            }
        }
    }
    printf("\n");
}
void DFS_visit(int Adj[MAX][MAX], int count[MAX], int n, int u, bool visited[MAX])
{
    visited[u] = true;
    printf("%d ", u);
    for (int i = 1; i <= count[u]; i++)
    {
        int v = Adj[u][i];
        if (!visited[v])
        {
            DFS_visit(Adj, count, n, v, visited);
        }
    }
}
// DFS Traversal
void DFS(int Adj[MAX][MAX], int count[MAX], int n, int s)
{
    bool visited[MAX] = {false};
    DFS_visit(Adj, count, n, s, visited);
    printf("\n");
}
int main()
{
    int n = 5;                                                 // Number of vertices
    int edges[][2] = {{1, 2}, {1, 3}, {2, 4}, {3, 4}, {4, 5}}; // Edge list
    int edgeCount = 5;
    bool directed = false; // Undirected graph
    int M[MAX][MAX];       // Adjacency matrix
    int Adj[MAX][MAX];     // Adjacency list
    int count[MAX];        // Count of adjacent vertices
    buildGraph(n, edges, edgeCount, directed, M, Adj, count);
    printf("BFS Traversal starting from vertex 1:\n");
    BFS(Adj, count, n, 1);
    printf("DFS Traversal starting from vertex 1:\n");
    DFS(Adj, count, n, 1);
    return 0;
}