from time import sleep

cdef class Sim():
    def __init__(self, double m_1, double m_2, double v_1i, double v_2i):
        cdef double v_1
        cdef double v_2
        cdef double u_1 = v_1i
        cdef double u_2 = v_2i

        cdef long long collisions = 0
        cdef bint will_collide = True

        while will_collide:
            v_1 = u_1
            v_2 = u_2

            u_1 = (m_1 - m_2)/(m_1 + m_2) * v_1 + 2 * m_2/(m_1 + m_2) * v_2
            u_2 = 2 * m_1/(m_1 + m_2) * v_1 + (m_2 - m_1)/(m_1 + m_2) * v_2

            collisions += 1

            if u_1 < 0:
                collisions += 1

            u_1 = abs(u_1)

            if u_2 > 0:
                if u_1 > u_2:
                    will_collide = True
                else:
                    will_collide = False
            elif v_2 < 0:
                will_collide = True

            #if törmänneet % 10**6 == 0:
            #    print(u_1, u_2)

        print()
        print(collisions)

Sim(1, 10**20, 0, -1)

sleep(5)