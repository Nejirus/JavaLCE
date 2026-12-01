/* The PS4 IntCache returns its data pointer and length in two registers.
 * Retain all temporary arrays for one outer layer query, then release them. */
#include <stdint.h>
#include <stdlib.h>

struct array { int *data; uint64_t length; };
struct allocation { struct allocation *next; int data[]; };
static struct allocation *head;

struct array preview_ints(int length) {
    if (length < 0) abort();
    struct allocation *a = calloc(1, sizeof(*a) + (size_t)length * sizeof(int));
    if (!a) abort();
    a->next = head;
    head = a;
    return (struct array){a->data, (uint64_t)length};
}

void release_preview_ints(void) {
    while (head) {
        struct allocation *previous = head->next;
        free(head);
        head = previous;
    }
}

/* Air, water and stone in a base preview all have zero emitted light.
 * The packed block write in 0x160220 still executes. */
void *preview_light_state(unsigned int packed) {
    if (packed != 0 && packed != 16 && packed != 144) abort();
    return NULL;
}
