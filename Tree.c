#include <stdio.h>
#include <stdlib.h>

#define SIZE 100

int tree[SIZE];
int index = -1;
void insert(int value)
{
    if (index >= SIZE - 1)
    {
        return;
    }
    else
    {
        tree[index++] = value;
    }
}
void inorder(int i)
{
    if (i > index)
    {
        return;
    }
    else
    {
        inorder(2 * i + 1);
        printf("%d ", tree[i]);
        inorder(2 * i + 2);
    }
}
void postorder(int i)
{
    if (i > index)
    {
        return;
    }
    else
    {
        postorder(2 * i + 1);
        postorder(2 * i + 2);
        printf("%d ", tree[i]);
    }
}
void preorder(int i)
{
    if (i > index)
    {
        return;
    }
    else
    {
        printf("%d ", tree[i]);
        preorder(2 * i + 1);
        preorder(2 * i + 2);
    }
}
int leafcount(int i)
{
    if (i > index)
    {
        return 0;
    }
    if (2 * i + 1 > index && 2 * i + 2 > index)
    {
        return 1;
    }
    return leafcount(2 * i + 1) + leafcount(2 * i + 2);
}
void printancestors(int i)
{
    if (i <= 0 || i > index)
    {
        return;
    }
    else
    {
        printancestors((i - 1) / 2);
        printf("%d ", tree[(i - 1) / 2]);
    }
}
int main()
{
    int n, val;
    scanf("%d", &n);
    for (int i = 0; i < n; i++)
    {
        tree[i] = -1;
    }
    for (int i = 0; i < n; i++)
    {
        scanf("%d", &val);
        insert(val);
    }
    inorder(0);
    printf("\n");
    preorder(0);
    printf("\n");
    postorder(0);
    printf("\n");
    printf("%d\n", leafcount(0));
    printancestors(n - 1);
    return 0;
}